# ai_router.py
from fastapi import APIRouter
from pydantic import BaseModel
from typing import List, Literal
from functools import lru_cache

# Use a slightly stronger checkpoint if your Space allows it.
# Fallback to small if base is too slow.
MODEL_NAME = "google/flan-t5-base"  # try "small" if needed

from transformers import AutoTokenizer, AutoModelForSeq2SeqLM

@lru_cache(maxsize=1)
def _load_model():
    tok = AutoTokenizer.from_pretrained(MODEL_NAME)
    mdl = AutoModelForSeq2SeqLM.from_pretrained(MODEL_NAME)
    return tok, mdl

class ChatTurn(BaseModel):
    role: Literal["user", "assistant", "system"]
    content: str

class AssistReq(BaseModel):
    conversation: List[ChatTurn]
    problem_hint: str | None = None

class AssistResp(BaseModel):
    reply: str

router = APIRouter(prefix="/ai", tags=["ai"])

# ---- Prompt builder (FLAN-style) ----
SYS = (
    "You are a careful home-repair assistant. "
    "Ask 1–2 clarifying questions if needed and give step-by-step DIY instructions. "
    "Include safety warnings. Keep it concise."
)

FEWSHOT = [
    # FLAN likes Instruction/Input/Response style
    {
        "instruction": "Give DIY steps and one safety warning.",
        "input": "Kitchen faucet handle is loose and wobbly.",
        "response": (
            "1) Turn off water under the sink.\n"
            "2) Pop the cap on the handle and tighten the set screw with a hex key.\n"
            "3) Re-seat the handle and test for wobble.\n"
            "Safety: Do not overtighten; you can crack the handle."
        ),
    },
    {
        "instruction": "Ask one clarifying question, then propose first steps.",
        "input": "Toilet keeps running.",
        "response": (
            "Question: Does the flapper fully seal the flush valve?\n"
            "If not: 1) Turn off water, drain tank. 2) Inspect/replace flapper. 3) Adjust chain length. "
            "If yes: Adjust fill valve height to stop overflow into the tube."
        ),
    },
]

def build_flan_prompt(turns: List[ChatTurn], hint: str | None) -> str:
    # Convert chat history to a single Instruction/Input pair
    # Last user message becomes Input; earlier context summarized
    user_msgs = [t.content.strip() for t in turns if t.role == "user"]
    last_user = user_msgs[-1] if user_msgs else ""
    context = " ".join(user_msgs[:-1])[-400:]  # brief context window

    parts = []
    parts.append(f"Instruction: {SYS}")
    if hint:
        parts.append(f"Context: Problem type = {hint}")
    if context:
        parts.append(f"Conversation context: {context}")

    # Few-shot exemplars
    for ex in FEWSHOT:
        parts.append(f"Instruction: {ex['instruction']}\nInput: {ex['input']}\nResponse: {ex['response']}")

    # The actual question
    parts.append(f"Instruction: {SYS}\nInput: {last_user}\nResponse:")
    return "\n\n".join(parts)

@router.post("/assist", response_model=AssistResp)
def assist(req: AssistReq):
    tok, mdl = _load_model()
    prompt = build_flan_prompt(req.conversation[-10:], req.problem_hint)

    inputs = tok(prompt, return_tensors="pt")
    out_ids = mdl.generate(
        **inputs,
        max_new_tokens=220,
        temperature=0.4,       # more deterministic
        top_p=0.9,
        repetition_penalty=1.15,
        num_beams=3,           # small beam search improves coherence
        early_stopping=True
    )
    text = tok.decode(out_ids[0], skip_special_tokens=True)
    # We always end the prompt with "Response:", so grab the continuation after it.
    reply = text.split("Response:")[-1].strip()
    return AssistResp(reply=reply or text.strip())
