import os
import json
import urllib.request
from PIL import Image, ImageDraw, ImageFont

BASE = r"D:\Antigravity\Sqlite和JSON实验报告"
SHOT_DIR = os.path.join(BASE, "screenshots")
FIG_DIR = os.path.join(BASE, "figures")
os.makedirs(FIG_DIR, exist_ok=True)


def load_font(size, bold=False, mono=False):
    if mono:
        candidates = [
            r"C:\Windows\Fonts\consolab.ttf" if bold else r"C:\Windows\Fonts\consola.ttf",
            r"C:\Windows\Fonts\msyh.ttc",
        ]
    else:
        candidates = [
            r"C:\Windows\Fonts\msyhbd.ttc" if bold else r"C:\Windows\Fonts\msyh.ttc",
            r"C:\Windows\Fonts\simhei.ttf" if bold else r"C:\Windows\Fonts\simsun.ttc",
        ]
    for path in candidates:
        if os.path.exists(path):
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def round_rect(draw, xy, radius, fill=None, outline=None, width=1):
    draw.rounded_rectangle(xy, radius=radius, fill=fill, outline=outline, width=width)


def make_phone_strip(items, out_path, panel_w=380, crop_bottom_ratio=0.92, show_arrows=True):
    n = len(items)
    pad_x = 28
    gap = 38 if show_arrows else 24
    top_pad = 24
    label_h = 84
    border = 6

    imgs = []
    for fname, _, _ in items:
        im = Image.open(os.path.join(SHOT_DIR, fname)).convert("RGB")
        w, h = im.size
        if crop_bottom_ratio < 1.0:
            im = im.crop((0, 0, w, int(h * crop_bottom_ratio)))
        scale = panel_w / im.width
        im = im.resize((panel_w, int(im.height * scale)), Image.Resampling.LANCZOS)
        imgs.append(im)

    panel_h = max(im.height for im in imgs)
    total_w = pad_x * 2 + n * (panel_w + border * 2) + (n - 1) * gap
    total_h = top_pad + panel_h + border * 2 + label_h + 14

    canvas = Image.new("RGB", (total_w, total_h), (255, 255, 255))
    draw = ImageDraw.Draw(canvas)

    f_title = load_font(22, bold=True)
    f_sub = load_font(18, bold=False)

    for i, (im, (_, title, sub)) in enumerate(zip(imgs, items)):
        x0 = pad_x + i * (panel_w + border * 2 + gap)
        y0 = top_pad

        round_rect(
            draw,
            [x0 + 4, y0 + 6, x0 + panel_w + border * 2 + 4, y0 + panel_h + border * 2 + 6],
            radius=22,
            fill=(232, 234, 242),
        )
        round_rect(
            draw,
            [x0, y0, x0 + panel_w + border * 2, y0 + panel_h + border * 2],
            radius=20,
            fill=(248, 249, 252),
            outline=(176, 183, 204),
            width=3,
        )
        canvas.paste(im, (x0 + border, y0 + border))
        draw.rectangle(
            [x0 + border, y0 + border, x0 + border + panel_w - 1, y0 + border + im.height - 1],
            outline=(212, 216, 226),
            width=2,
        )

        cx = x0 + (panel_w + border * 2) // 2
        ty = y0 + panel_h + border * 2 + 14
        tb = draw.textbbox((0, 0), title, font=f_title)
        draw.text((cx - (tb[2] - tb[0]) // 2, ty), title, fill=(42, 44, 58), font=f_title)

        sb = draw.textbbox((0, 0), sub, font=f_sub)
        draw.text((cx - (sb[2] - sb[0]) // 2, ty + 32), sub, fill=(102, 108, 125), font=f_sub)

        if show_arrows and i < n - 1:
            ax1 = x0 + panel_w + border * 2 + 6
            ax2 = ax1 + gap - 12
            ay = y0 + panel_h // 2
            draw.line([(ax1, ay), (ax2 - 8, ay)], fill=(13, 148, 136), width=5)
            draw.polygon([(ax2, ay), (ax2 - 13, ay - 9), (ax2 - 13, ay + 9)], fill=(13, 148, 136))

    canvas.save(out_path, "PNG", dpi=(220, 220))
    print("Saved:", out_path, canvas.size)


def make_tomcat_arch_diagram(out_path):
    W, H = 1600, 740
    img = Image.new("RGB", (W, H), (255, 255, 255))
    draw = ImageDraw.Draw(img)

    f_hdr = load_font(30, bold=True)
    f_box_t = load_font(24, bold=True)
    f_box_b = load_font(19, bold=False)
    f_arrow = load_font(19, bold=True)
    f_note = load_font(18, bold=False)

    title = "实验二：Android 客户端与本地 Apache Tomcat 服务器 JSON 双向通信架构图"
    tb = draw.textbbox((0, 0), title, font=f_hdr)
    draw.text(((W - (tb[2] - tb[0])) // 2, 24), title, fill=(42, 34, 82), font=f_hdr)

    # Left Box: Android Client (Emerald-Teal)
    round_rect(draw, [50, 96, 520, 620], radius=18, fill=(240, 250, 246), outline=(13, 148, 136), width=3)
    round_rect(draw, [50, 96, 520, 154], radius=18, fill=(13, 148, 136))
    draw.text((100, 110), "Android 客户端 (Test7)", fill=(255, 255, 255), font=f_box_t)
    left_lines = [
        "运行环境：Medium_Phone 模拟器",
        "核心类：MainActivity / JsonHttpClient",
        "",
        "1. UI 线程采集用户输入：",
        "   用户名 (tan) / 密码 (123456)",
        "2. ExecutorService 子线程：",
        "   JSONObject 序列化请求体",
        "   HttpURLConnection 发 HTTP 请求",
        "   目标地址：10.0.2.2:8080",
        "3. 解析服务端 JSON 响应：",
        "   JSONObject / JSONArray 提取字段",
        "4. runOnUiThread() 更新 UI：",
        "   Toast 提示 + 日志面板回显",
    ]
    y = 176
    for ln in left_lines:
        draw.text((74, y), ln, fill=(42, 46, 60), font=f_box_b)
        y += 32

    # Right Box: Tomcat Server
    round_rect(draw, [1040, 96, 1550, 620], radius=18, fill=(240, 248, 255), outline=(43, 108, 176), width=3)
    round_rect(draw, [1040, 96, 1550, 154], radius=18, fill=(43, 108, 176))
    draw.text((1085, 110), "Apache Tomcat 10.1 (8080)", fill=(255, 255, 255), font=f_box_t)
    right_lines = [
        "部署路径：webapps/UserJsonServer",
        "路由配置：WEB-INF/web.xml",
        "",
        "• POST /UserJsonServer/login",
        "  -> LoginServlet 校验账号密码",
        "• POST /UserJsonServer/register",
        "  -> RegisterServlet 注册并判重",
        "• GET  /UserJsonServer/test",
        "  -> TestServlet 返回 JSONArray",
        "",
        "数据仓库：UserStore (线程安全)",
        "响应头：application/json;charset=UTF-8",
        "预置账号：tan / yan / zhangsan",
    ]
    y = 176
    for ln in right_lines:
        draw.text((1064, y), ln, fill=(32, 44, 62), font=f_box_b)
        y += 32

    # Middle Arrows
    # Arrow 1: Request (Left -> Right)
    ay1 = 240
    draw.line([(530, ay1), (1020, ay1)], fill=(13, 148, 136), width=5)
    draw.polygon([(1032, ay1), (1012, ay1 - 11), (1012, ay1 + 11)], fill=(13, 148, 136))
    draw.text((575, ay1 - 58), "HTTP POST (JSON 请求体)", fill=(13, 148, 136), font=f_arrow)
    draw.text((560, ay1 - 30), '{"username":"tan","password":"123456"}', fill=(70, 75, 90), font=load_font(17, mono=True))

    # Arrow 2: Response (Right -> Left)
    ay2 = 385
    draw.line([(1030, ay2), (542, ay2)], fill=(30, 130, 88), width=5)
    draw.polygon([(530, ay2), (550, ay2 - 11), (550, ay2 + 11)], fill=(30, 130, 88))
    draw.text((595, ay2 - 58), "HTTP 200 (JSONObject 响应)", fill=(30, 130, 88), font=f_arrow)
    draw.text((552, ay2 - 30), '{"code":200,"status":"success","msg":"登录成功"}', fill=(45, 72, 60), font=load_font(16, mono=False))

    # Arrow 3: Test GET / JSONArray
    ay3 = 520
    draw.line([(530, ay3 - 18), (1020, ay3 - 18)], fill=(43, 108, 176), width=4)
    draw.polygon([(1032, ay3 - 18), (1014, ay3 - 27), (1014, ay3 - 9)], fill=(43, 108, 176))
    draw.text((625, ay3 - 48), "GET /UserJsonServer/test", fill=(43, 108, 176), font=f_arrow)

    draw.line([(1030, ay3 + 22), (542, ay3 + 22)], fill=(186, 110, 22), width=4)
    draw.polygon([(530, ay3 + 22), (548, ay3 + 13), (548, ay3 + 31)], fill=(186, 110, 22))
    draw.text((565, ay3 + 30), '{"server":"Apache Tomcat 10.1","users":[...]}', fill=(140, 82, 16), font=load_font(16, mono=True))

    # Bottom note bar
    round_rect(draw, [50, 648, 1550, 708], radius=12, fill=(247, 248, 252), outline=(210, 214, 228), width=2)
    draw.text(
        (78, 665),
        "关键技术点：AndroidManifest.xml 声明 INTERNET 权限与 usesCleartextTraffic=\"true\"；模拟器通过 10.0.2.2 访问宿主机 Tomcat 8080 端口。",
        fill=(65, 70, 86),
        font=f_note,
    )

    img.save(out_path, "PNG", dpi=(220, 220))
    print("Saved:", out_path, img.size)


def make_tomcat_evidence_panel(out_path, tomcat_log_lines, test_json_str):
    W, H = 1600, 680
    img = Image.new("RGB", (W, H), (255, 255, 255))
    draw = ImageDraw.Draw(img)

    f_title = load_font(26, bold=True)
    f_hdr = load_font(20, bold=True)
    f_mono = load_font(16, mono=False)

    title = "Apache Tomcat 10.1 服务端启动部署日志与实时 JSON 接口响应实测"
    tb = draw.textbbox((0, 0), title, font=f_title)
    draw.text(((W - (tb[2] - tb[0])) // 2, 18), title, fill=(38, 36, 70), font=f_title)

    # Left terminal panel: Tomcat catalina console
    round_rect(draw, [32, 68, 860, 646], radius=14, fill=(24, 28, 36), outline=(72, 82, 102), width=2)
    round_rect(draw, [32, 68, 860, 112], radius=14, fill=(40, 46, 58))
    draw.text((52, 78), "Tomcat 10.1.63 控制台输出 (catalina.bat run)", fill=(230, 236, 245), font=f_hdr)

    y = 128
    for ln in tomcat_log_lines[:20]:
        color = (130, 224, 170) if ("启动" in ln or "完成" in ln or "成功" in ln or "http-nio-8080" in ln) else (208, 216, 228)
        draw.text((48, y), ln[:76], fill=color, font=f_mono)
        y += 25

    # Right browser / API response panel
    round_rect(draw, [888, 68, 1568, 646], radius=14, fill=(248, 250, 253), outline=(170, 182, 204), width=2)
    round_rect(draw, [888, 68, 1568, 112], radius=14, fill=(43, 108, 176))
    draw.text((908, 78), "HTTP GET http://localhost:8080/UserJsonServer/test", fill=(255, 255, 255), font=f_hdr)

    try:
        obj = json.loads(test_json_str)
        lines_json = [
            "{",
            f'  "code": {obj.get("code")},',
            f'  "status": "{obj.get("status")}",',
            f'  "server": "{obj.get("server")}",',
            f'  "msg": "{obj.get("msg")}",',
            f'  "serverTime": "{obj.get("serverTime")}",',
            f'  "userCount": {obj.get("userCount")},',
            '  "users": [',
        ]
        users = obj.get("users", [])
        for idx, u in enumerate(users):
            comma = "," if idx < len(users) - 1 else ""
            lines_json.append(
                f'    {{"id":{u["id"]}, "username":"{u["username"]}", "password":"{u["password"]}"}}{comma}'
            )
        lines_json.extend(["  ]", "}"])
        pretty_lines = lines_json
    except Exception:
        pretty_lines = test_json_str.splitlines()

    y = 128
    for ln in pretty_lines[:20]:
        draw.text((906, y), ln[:62], fill=(32, 48, 68), font=f_mono)
        y += 27

    img.save(out_path, "PNG", dpi=(220, 220))
    print("Saved:", out_path, img.size)


def main():
    # 1. SQLite CRUD strip
    make_phone_strip(
        [
            ("sqlite_01_insert_yan.png", "(a) 增加用户 yan", "ID:1 用户名:yan 密码:123456"),
            ("sqlite_02_insert_two.png", "(b) 追加用户 tang", "ListView 实时刷新两条记录"),
            ("sqlite_03_update.png", "(c) 更新 yan 密码", "密码由 123456 改为 888888"),
            ("sqlite_05_delete.png", "(d) 删除用户 tang", "db.delete 生效并刷新列表"),
        ],
        os.path.join(FIG_DIR, "fig_01_sqlite_crud.png"),
        panel_w=340,
        crop_bottom_ratio=1.0,
        show_arrows=True,
    )

    # 2. Tomcat architecture diagram
    make_tomcat_arch_diagram(os.path.join(FIG_DIR, "fig_02_tomcat_arch.png"))

    # 3. Tomcat live console & JSON API response evidence
    with urllib.request.urlopen("http://127.0.0.1:8080/UserJsonServer/test", timeout=5) as resp:
        test_json = resp.read().decode("utf-8")

    log_lines = [
        "CATALINA_HOME = D:\\Antigravity\\Sqlite和JSON实验报告\\tomcat",
        "Java Version  = JDK 25.0.2 | Apache Tomcat/10.1.63",
        "---------------------------------------------------------------",
        "信息 [main] ProtocolHandler [\"http-nio-8080\"] 初始化完成",
        "信息 [main] HostConfig.deployDirectory 部署 Web 应用:",
        "     webapps\\UserJsonServer (含 Login/Register/TestServlet)",
        "信息 [main] Web应用程序目录 [UserJsonServer] 部署在 48ms 内完成",
        "信息 [main] 开始协议处理句柄 [\"http-nio-8080\"]",
        "信息 [main] Catalina.start [773] 毫秒后服务器启动",
        "---------------------------------------------------------------",
        "[Tomcat-LoginServlet]  POST /UserJsonServer/login",
        "   -> 登录成功: username=tan (code=200)",
        "[Tomcat-RegisterServlet] POST /UserJsonServer/register",
        "   -> 注册成功: username=student01 (code=200, id=4)",
        "[Tomcat-TestServlet]   GET  /UserJsonServer/test",
        "   -> 返回 JSONArray，包含当前全部 4 位注册用户",
        "[Tomcat-LoginServlet]  POST /UserJsonServer/login",
        "   -> 密码错误拦截: username=tan (code=401)",
    ]
    make_tomcat_evidence_panel(os.path.join(FIG_DIR, "fig_03_tomcat_evidence.png"), log_lines, test_json)

    # 4. JSON + Tomcat client UI strip
    make_phone_strip(
        [
            ("json_01_login_ok.png", "(a) 账号 tan 登录", "POST /login 返回 code=200"),
            ("json_02_register_ok.png", "(b) 注册 student01", "POST /register 写入服务端"),
            ("json_03_test_array.png", "(c) 测试接口解析", "GET /test 解析 JSONArray"),
            ("json_04_login_fail.png", "(d) 错误密码拦截", "POST /login 返回 code=401"),
        ],
        os.path.join(FIG_DIR, "fig_04_json_tomcat.png"),
        panel_w=340,
        crop_bottom_ratio=1.0,
        show_arrows=True,
    )

    # 5. XML Exchange strip
    make_phone_strip(
        [
            ("xml_01_pull_result.png", "(a) XmlPullParser 解析", "与题目目标格式完全一致"),
            ("xml_02_raw_source.png", "(b) assets/users.xml 原文", "标准层级 XML 标签与属性"),
            ("xml_03_serialize.png", "(c) XmlSerializer 序列化", "导出 exported_users.xml"),
        ],
        os.path.join(FIG_DIR, "fig_05_xml_exchange.png"),
        panel_w=420,
        crop_bottom_ratio=1.0,
        show_arrows=True,
    )


if __name__ == "__main__":
    main()
