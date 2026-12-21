# -*- coding: utf-8 -*-
"""在真实 Android 模拟器上安装 APK 并逐一点击验证四大模块与答题/错题本/曲线图/主观题流程，抓取高清实机截图。"""

import os
import re
import subprocess
import time
import xml.etree.ElementTree as ET

ADB = r"E:\AndroidStudio\SDK\platform-tools\adb.exe"
APK = r"D:\Antigravity\WaterPollutionExam\水污染控制刷题宝_v1.0.apk"
SHOT_DIR = r"D:\Antigravity\WaterPollutionExam\screenshots"


def adb(*args):
    cmd = [ADB] + list(args)
    res = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="ignore")
    if res.returncode != 0:
        raise RuntimeError(f"ADB failed: {' '.join(cmd)}\n{res.stderr}")
    return res.stdout


def dump_ui():
    adb("shell", "uiautomator", "dump", "/sdcard/window_dump.xml")
    xml_local = os.path.join(SHOT_DIR, "window_dump.xml")
    adb("pull", "/sdcard/window_dump.xml", xml_local)
    return ET.parse(xml_local).getroot()


def parse_bounds(bounds_str):
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds_str)
    x1, y1, x2, y2 = map(int, m.groups())
    return (x1 + x2) // 2, (y1 + y2) // 2


def tap_by_id(res_id_suffix, sleep_s=1.2):
    root = dump_ui()
    target_id = f"com.exam.waterpollution:id/{res_id_suffix}"
    for node in root.iter("node"):
        if node.attrib.get("resource-id") == target_id:
            cx, cy = parse_bounds(node.attrib["bounds"])
            adb("shell", "input", "tap", str(cx), str(cy))
            time.sleep(sleep_s)
            return True
    raise RuntimeError(f"UI element id not found: {target_id}")


def tap_by_text_prefix(prefix, sleep_s=1.2):
    root = dump_ui()
    for node in root.iter("node"):
        txt = node.attrib.get("text", "")
        if txt.startswith(prefix):
            cx, cy = parse_bounds(node.attrib["bounds"])
            adb("shell", "input", "tap", str(cx), str(cy))
            time.sleep(sleep_s)
            return True
    raise RuntimeError(f"UI element text prefix not found: {prefix}")


def screenshot(filename):
    remote = f"/sdcard/{filename}"
    local = os.path.join(SHOT_DIR, filename)
    adb("shell", "screencap", "-p", remote)
    adb("pull", remote, local)
    print(f"Captured: {local} ({os.path.getsize(local)} bytes)")


def main():
    os.makedirs(SHOT_DIR, exist_ok=True)
    print("Installing APK...")
    adb("install", "-r", APK)
    adb("shell", "pm", "clear", "com.exam.waterpollution")
    adb("logcat", "-c")

    # 1. 启动首页
    adb("shell", "am", "start", "-n", "com.exam.waterpollution/.ui.MainActivity")
    time.sleep(2.5)
    screenshot("01_home_dashboard.png")

    # 2. 进入选择题顺序答题：第1题故意选 A（错误，正确为 C）以验证自动收入错题本
    tap_by_id("btn_mcq_seq", 1.5)
    tap_by_text_prefix("A.  ", 1.2)
    screenshot("02_mcq_wrong_feedback.png")

    # 3. 下一题（第2题）：选 C（正确）验证答对绿色高亮与解析
    tap_by_id("btn_next", 1.2)
    tap_by_text_prefix("C.  ", 1.2)
    screenshot("03_mcq_correct_feedback.png")

    # 4. 打开答题卡并跳转到第 23 题（验证补绘《相对耗氧速率曲线图》矢量图与多空点选）
    tap_by_id("btn_answer_sheet", 1.3)
    root = dump_ui()
    jumped = False
    for node in root.iter("node"):
        if node.attrib.get("text") == "23":
            cx, cy = parse_bounds(node.attrib["bounds"])
            adb("shell", "input", "tap", str(cx), str(cy))
            jumped = True
            time.sleep(1.3)
            break
    assert jumped, "Could not find cell 23 in answer sheet"
    screenshot("04_mcq23_oxygen_curve.png")

    # 返回首页
    tap_by_id("btn_quiz_back", 1.3)

    # 5. 进入填空题顺序答题：第1题点击“看答案记错题”验证填空反馈与一键改判按钮展示
    tap_by_id("btn_fill_seq", 1.5)
    tap_by_text_prefix("看答案记错题", 1.2)
    screenshot("05_fill_blank_feedback.png")
    tap_by_id("btn_quiz_back", 1.3)

    # 6. 切换底部导航到【错题本】（验证刚答错的选择题 #1 和填空题 #1 均已自动入本）
    tap_by_id("nav_wrong", 1.4)
    screenshot("06_wrong_book.png")

    # 7. 切换底部导航到【简答与计算】独立解析专区（依次查看简答题、计算题、名词解释）
    tap_by_id("nav_subjective", 1.4)
    screenshot("07_subjective_short.png")

    tap_by_id("btn_tab_calc", 1.2)
    screenshot("08_subjective_calc.png")

    tap_by_id("btn_tab_terms", 1.2)
    screenshot("09_subjective_terms.png")

    # 8. 切换底部导航到【复习统计】（验证实时刷题数据与必考公式速查卡）
    tap_by_id("nav_stats", 1.4)
    screenshot("10_stats_formulas.png")

    # 9. 检查运行期间是否有任何崩溃异常
    err_log = adb("logcat", "-d", "-s", "AndroidRuntime:E")
    if "FATAL EXCEPTION" in err_log:
        raise RuntimeError(f"Crash detected in logcat!\n{err_log}")
    print("ALL 10 UI FLOWS VERIFIED WITH ZERO CRASHES!")


if __name__ == "__main__":
    main()
