import pathlib
r = pathlib.Path(__file__).resolve().parent.parent
t = (r/"src/app.tpl.html").read_text(encoding="utf-8")
t = t.replace("/*DATA*/", (r/"src/data.js").read_text(encoding="utf-8")).replace("/*OV*/", (r/"src/ov.js").read_text(encoding="utf-8"))
(r/"app/src/main/assets/app.html").write_text(t, encoding="utf-8")
print("ok", len(t))
