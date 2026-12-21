# -*- coding: utf-8 -*-
"""汇总校验全部 229 道试题，并导出 JSON 题库、Markdown 答案解析与 Word (.docx) 精校文档。"""

import json
import os
import sys

from docx import Document
from docx.shared import Pt, RGBColor, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn

from sec1_terms import SEC1_TERMS
from sec2_mcq import SEC2_MCQ
from sec3_fill import SEC3_FILL
from sec4_short import SEC4_SHORT
from sec5_calc import SEC5_CALC

OUT_DIR = r"D:\Antigravity\WaterPollutionExam"


def validate_and_build_json():
    assert len(SEC1_TERMS) == 31, f"Expected 31 terms, got {len(SEC1_TERMS)}"
    assert len(SEC2_MCQ) == 59, f"Expected 59 MCQs, got {len(SEC2_MCQ)}"
    assert len(SEC3_FILL) == 97, f"Expected 97 fill items, got {len(SEC3_FILL)}"
    assert len(SEC4_SHORT) == 28, f"Expected 28 short items, got {len(SEC4_SHORT)}"
    assert len(SEC5_CALC) == 14, f"Expected 14 calc items, got {len(SEC5_CALC)}"

    questions = []

    # 1. 名词解释题 (31)
    for idx, (num, term, definition) in enumerate(SEC1_TERMS, start=1):
        assert num == idx, f"Term numbering mismatch at {idx}: {num}"
        assert term and definition
        questions.append({
            "uid": f"term_{num:03d}",
            "section": "terms",
            "number": num,
            "subType": "term",
            "stem": term,
            "blankLabels": [],
            "options": [],
            "answers": [definition],
            "acceptedAliases": [],
            "unorderedBlanks": False,
            "hasCustomDiagram": False,
            "answerText": definition,
            "explanation": definition,
        })

    # 2. 选择题 (59)
    for idx, item in enumerate(SEC2_MCQ, start=1):
        num = item["number"]
        assert num == idx, f"MCQ numbering mismatch at {idx}: {num}"
        opts = [{"key": k, "text": t} for k, t in item["options"]]
        valid_keys = {k for k, _ in item["options"]}
        assert valid_keys == {"A", "B", "C", "D"}, f"MCQ {num} invalid option keys"
        for ans in item["answers"]:
            assert ans in valid_keys, f"MCQ {num} answer {ans} not in options"
        blank_labels = item.get("blankLabels", [])
        if item["subType"] != "single":
            assert len(blank_labels) == len(item["answers"]), f"MCQ {num} blankLabels mismatch"
            ans_text = "；".join(f"{lbl} → {a}" for lbl, a in zip(blank_labels, item["answers"]))
        else:
            ans_text = item["answers"][0]
        questions.append({
            "uid": f"mcq_{num:03d}",
            "section": "mcq",
            "number": num,
            "subType": item["subType"],
            "stem": item["stem"],
            "blankLabels": blank_labels,
            "options": opts,
            "answers": item["answers"],
            "acceptedAliases": [],
            "unorderedBlanks": False,
            "hasCustomDiagram": bool(item.get("hasCustomDiagram", False)),
            "answerText": ans_text,
            "explanation": item["explanation"],
        })

    # 3. 填空题 (97)
    for idx, (num, stem, answers, aliases, unordered, explanation) in enumerate(SEC3_FILL, start=1):
        assert num == idx, f"Fill numbering mismatch at {idx}: {num}"
        blank_cnt = stem.count("___")
        if num == 5:
            assert blank_cnt == 0 and len(answers) == 0
            sub_type = "fill_context"
            ans_text = "（原卷自动编号断行，合并至第 6 题作答）"
        else:
            assert blank_cnt == len(answers) and blank_cnt >= 1, (
                f"Fill {num} blank count {blank_cnt} != answers {len(answers)}: {stem}"
            )
            assert len(aliases) == len(answers), f"Fill {num} aliases length mismatch"
            for a, al_list in zip(answers, aliases):
                assert a in al_list, f"Fill {num} primary answer '{a}' missing from aliases {al_list}"
            sub_type = "fill"
            ans_text = "  |  ".join(answers)
        questions.append({
            "uid": f"fill_{num:03d}",
            "section": "fill",
            "number": num,
            "subType": sub_type,
            "stem": stem,
            "blankLabels": [f"第 {i+1} 空" for i in range(len(answers))],
            "options": [],
            "answers": answers,
            "acceptedAliases": aliases,
            "unorderedBlanks": unordered,
            "hasCustomDiagram": False,
            "answerText": ans_text,
            "explanation": explanation,
        })

    # 4. 简答题 (28)
    for idx, (num, stem, solution) in enumerate(SEC4_SHORT, start=1):
        assert num == idx, f"Short numbering mismatch at {idx}: {num}"
        assert stem and solution
        questions.append({
            "uid": f"short_{num:03d}",
            "section": "short",
            "number": num,
            "subType": "short",
            "stem": stem,
            "blankLabels": [],
            "options": [],
            "answers": [solution],
            "acceptedAliases": [],
            "unorderedBlanks": False,
            "hasCustomDiagram": False,
            "answerText": solution,
            "explanation": solution,
        })

    # 5. 计算题 (14)
    for idx, (num, stem, summary, steps) in enumerate(SEC5_CALC, start=1):
        assert num == idx, f"Calc numbering mismatch at {idx}: {num}"
        assert stem and summary and steps
        questions.append({
            "uid": f"calc_{num:03d}",
            "section": "calc",
            "number": num,
            "subType": "calc",
            "stem": stem,
            "blankLabels": [],
            "options": [],
            "answers": [summary],
            "acceptedAliases": [],
            "unorderedBlanks": False,
            "hasCustomDiagram": False,
            "answerText": summary,
            "explanation": steps,
        })

    assert len(questions) == 229, f"Total questions expected 229, got {len(questions)}"

    bank = {
        "title": "《水污染控制工程》试题库",
        "version": "1.0.0",
        "totalCount": 229,
        "sections": [
            {"id": "terms", "title": "一、名词解释题", "mode": "reference", "count": 31},
            {"id": "mcq", "title": "二、水污染控制工程选择题", "mode": "quiz", "count": 59},
            {"id": "fill", "title": "三、填空题", "mode": "quiz", "count": 97},
            {"id": "short", "title": "四、简答题", "mode": "reference", "count": 28},
            {"id": "calc", "title": "五、水污染控制工程计算题", "mode": "reference", "count": 14},
        ],
        "questions": questions,
    }
    return bank


def export_markdown(bank, md_path):
    lines = [
        "# 《水污染控制工程》试题库（全五大题 229 道完整精校答案与解析）",
        "",
        "> **题库结构与校核说明**",
        "> - **总题量**：共五大题 **229 道**（名词解释 31 道 + 选择题 59 道 + 填空题 97 道 + 简答题 28 道 + 计算题 14 道）。",
        "> - **原卷三处排版勘误说明**：",
        ">   1. 选择题第 5 题选项 A 原卷印作 `KMnO₇`，实为高锰酸钾 `KMnO₄`；第 23 题原卷漏印“相对耗氧速率曲线图”，已在解析与 App 中按《水污染控制工程》教材补齐 4 条标准曲线（①可生化→C、②难生化→D、③不可生化无毒→A、④不可生化有毒→B）。",
        ">   2. 填空题第 5、6 题原卷因自动编号断行将同一句话拆成两行，已在保留原题号（确保全卷 229 题编号与原卷严格一一对应）的同时在第 6 题补齐完整句。",
        ">   3. 填空题第 61 题原卷已将答案 `25～30%` 印在下划线上，已还原为标准填空项。",
        "",
        "---",
        "",
        "## 一、名词解释题（共 31 题）",
        "",
    ]

    by_sec = {s["id"]: [] for s in bank["sections"]}
    for q in bank["questions"]:
        by_sec[q["section"]].append(q)

    for q in by_sec["terms"]:
        lines.append(f"### {q['number']}. {q['stem']}")
        lines.append(f"**【答】** {q['answerText']}")
        lines.append("")

    lines.extend(["---", "", "## 二、水污染控制工程选择题（共 59 题）", ""])
    for q in by_sec["mcq"]:
        lines.append(f"**{q['number']}、{q['stem']}**")
        for opt in q["options"]:
            lines.append(f"- {opt['key']}. {opt['text']}")
        if q["number"] == 23:
            lines.extend([
                "",
                "```text",
                "相对耗氧速率 (%)",
                "  ▲             ╱ ① 可生化的 (C)",
                "  │          ╱",
                "  │       ╱        ─── ② 难生化的 (D)",
                "  │    ╱     ─────╱",
                "100% ┼════════════════════════════ ③ 不可生化无毒的 (A) [内源呼吸基准线]",
                "  │    ╲",
                "  │       ╲",
                "  │          ╲ ④ 不可生化有毒的 (B)",
                "  └───────────────────────────────► 有机物浓度 C",
                "```",
            ])
        lines.append(f"- **【标准答案】**：**{q['answerText']}**")
        lines.append(f"- **【解析】**：{q['explanation']}")
        lines.append("")

    lines.extend(["---", "", "## 三、填空题（共 97 题）", ""])
    for q in by_sec["fill"]:
        lines.append(f"**{q['number']}.** {q['stem']}")
        lines.append(f"- **【标准答案】**：**{q['answerText']}**" + (" *(各空顺序可互换)*" if q["unorderedBlanks"] else ""))
        lines.append(f"- **【解析】**：{q['explanation']}")
        lines.append("")

    lines.extend(["---", "", "## 四、简答题（共 28 题）", ""])
    for q in by_sec["short"]:
        lines.append(f"### {q['number']}. {q['stem']}")
        lines.append(q["explanation"])
        lines.append("")

    lines.extend(["---", "", "## 五、水污染控制工程计算题（共 14 题）", ""])
    for q in by_sec["calc"]:
        lines.append(f"### {q['number']}. {q['stem']}")
        lines.append(f"- **【结果速览】**：**{q['answerText']}**")
        lines.append("")
        lines.append(q["explanation"])
        lines.append("")

    with open(md_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))


def set_run_font(run, font_name="微软雅黑", size_pt=10.5, bold=False, color=None):
    run.font.name = font_name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), font_name)
    run.font.size = Pt(size_pt)
    run.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)


def export_docx(bank, docx_path):
    doc = Document()
    style = doc.styles["Normal"]
    style.font.name = "微软雅黑"
    style._element.rPr.rFonts.set(qn("w:eastAsia"), "微软雅黑")
    style.font.size = Pt(10.5)

    for sec in doc.sections:
        sec.top_margin = Inches(0.8)
        sec.bottom_margin = Inches(0.8)
        sec.left_margin = Inches(0.85)
        sec.right_margin = Inches(0.85)

    # Title
    title_p = doc.add_paragraph()
    title_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = title_p.add_run("《水污染控制工程》试题库\n完整精校答案与详细解题过程")
    set_run_font(r, size_pt=18, bold=True, color=(2, 132, 199))

    sub_p = doc.add_paragraph()
    sub_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r_sub = sub_p.add_run("全五大题共 229 题（名词解释 31 · 选择 59 · 填空 97 · 简答 28 · 计算 14）")
    set_run_font(r_sub, size_pt=10.5, bold=False, color=(15, 118, 110))

    note_p = doc.add_paragraph()
    r_n = note_p.add_run(
        "【校核说明】本文档对原卷全部 229 题逐题核验：①补齐选择题第 23 题原卷缺失的“相对耗氧速率曲线”对应关系；"
        "②保留填空题第 5、6 题原卷断行编号并在第 6 题合成完整句；③计算题全部经独立数值脚本验算电中性、物料平衡与单位换算。"
    )
    set_run_font(r_n, size_pt=9.5, color=(80, 90, 100))

    by_sec = {s["id"]: [] for s in bank["sections"]}
    for q in bank["questions"]:
        by_sec[q["section"]].append(q)

    def add_section_header(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(6)
        run = p.add_run(text)
        set_run_font(run, size_pt=14, bold=True, color=(2, 132, 199))

    # Section 1
    add_section_header("一、名词解释题（共 31 题）")
    for q in by_sec["terms"]:
        p = doc.add_paragraph()
        p.paragraph_format.space_after = Pt(4)
        r1 = p.add_run(f"{q['number']}. {q['stem']}：")
        set_run_font(r1, size_pt=10.5, bold=True, color=(15, 23, 42))
        r2 = p.add_run(q["answerText"])
        set_run_font(r2, size_pt=10.5, color=(51, 65, 85))

    # Section 2
    add_section_header("二、水污染控制工程选择题（共 59 题）")
    for q in by_sec["mcq"]:
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(6)
        p.paragraph_format.space_after = Pt(2)
        r_q = p.add_run(f"{q['number']}、{q['stem']}")
        set_run_font(r_q, size_pt=10.5, bold=True, color=(15, 23, 42))

        opt_p = doc.add_paragraph()
        opt_p.paragraph_format.left_indent = Inches(0.2)
        opt_p.paragraph_format.space_after = Pt(2)
        opt_str = "\n".join(f"{o['key']}. {o['text']}" for o in q["options"])
        r_o = opt_p.add_run(opt_str)
        set_run_font(r_o, size_pt=10, color=(51, 65, 85))

        ans_p = doc.add_paragraph()
        ans_p.paragraph_format.left_indent = Inches(0.2)
        ans_p.paragraph_format.space_after = Pt(4)
        ra = ans_p.add_run(f"【答案】{q['answerText']}    ")
        set_run_font(ra, size_pt=10, bold=True, color=(13, 148, 136))
        re = ans_p.add_run(f"【解析】{q['explanation']}")
        set_run_font(re, size_pt=9.5, color=(71, 85, 105))

    # Section 3
    add_section_header("三、填空题（共 97 题）")
    for q in by_sec["fill"]:
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(4)
        p.paragraph_format.space_after = Pt(1)
        r_q = p.add_run(f"{q['number']}. {q['stem']}")
        set_run_font(r_q, size_pt=10.5, bold=False, color=(15, 23, 42))

        ans_p = doc.add_paragraph()
        ans_p.paragraph_format.left_indent = Inches(0.2)
        ans_p.paragraph_format.space_after = Pt(3)
        ra = ans_p.add_run(f"【答案】{q['answerText']}")
        set_run_font(ra, size_pt=10, bold=True, color=(13, 148, 136))
        re = ans_p.add_run(f"  ｜  {q['explanation']}")
        set_run_font(re, size_pt=9.5, color=(100, 116, 139))

    # Section 4
    add_section_header("四、简答题（共 28 题）")
    for q in by_sec["short"]:
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(2)
        rq = p.add_run(f"{q['number']}. {q['stem']}")
        set_run_font(rq, size_pt=11, bold=True, color=(2, 132, 199))

        ap = doc.add_paragraph()
        ap.paragraph_format.left_indent = Inches(0.15)
        ap.paragraph_format.space_after = Pt(5)
        is_flow = "→" in q["explanation"] and "┌" in q["explanation"]
        ra = ap.add_run(q["explanation"])
        set_run_font(ra, font_name="Consolas" if False else "微软雅黑", size_pt=10, color=(30, 41, 59))

    # Section 5
    add_section_header("五、水污染控制工程计算题（共 14 题）")
    for q in by_sec["calc"]:
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(2)
        rq = p.add_run(f"{q['number']}. {q['stem']}")
        set_run_font(rq, size_pt=11, bold=True, color=(2, 132, 199))

        sp = doc.add_paragraph()
        sp.paragraph_format.left_indent = Inches(0.15)
        sp.paragraph_format.space_after = Pt(2)
        rs = sp.add_run(f"【结果速览】{q['answerText']}")
        set_run_font(rs, size_pt=10, bold=True, color=(13, 148, 136))

        ep = doc.add_paragraph()
        ep.paragraph_format.left_indent = Inches(0.15)
        ep.paragraph_format.space_after = Pt(6)
        re = ep.add_run(q["explanation"])
        set_run_font(re, size_pt=10, color=(30, 41, 59))

    doc.save(docx_path)


if __name__ == "__main__":
    os.makedirs(OUT_DIR, exist_ok=True)
    bank = validate_and_build_json()
    json_path = os.path.join(OUT_DIR, "question_bank.json")
    md_path = os.path.join(OUT_DIR, "《水污染控制工程》试题库_完整精校答案与解析.md")
    docx_path = os.path.join(OUT_DIR, "《水污染控制工程》试题库_完整精校答案与解析.docx")

    with open(json_path, "w", encoding="utf-8") as f:
        json.dump(bank, f, ensure_ascii=False, indent=2)
    export_markdown(bank, md_path)
    export_docx(bank, docx_path)

    print(f"SUCCESS! Validated {bank['totalCount']} questions.")
    print("JSON :", json_path, os.path.getsize(json_path), "bytes")
    print("MD   :", md_path, os.path.getsize(md_path), "bytes")
    print("DOCX :", docx_path, os.path.getsize(docx_path), "bytes")
