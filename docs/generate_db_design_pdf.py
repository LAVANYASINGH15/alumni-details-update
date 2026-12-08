"""
Generates the single-PDF Database Design deliverable:
  1. Conceptual design  (class diagram)
  2. Logical design     (OR mapping + relational schema diagram)
  3. Implementation     (create / alter / insert scripts, verbatim)

Usage:   pip install reportlab   &&   python generate_db_design_pdf.py
Edit the three constants below first.
"""
import os
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.platypus import (Flowable, PageBreak, Paragraph, Preformatted,
                                SimpleDocTemplate, Spacer, Table, TableStyle, KeepTogether)

# ----------------------------- EDIT THESE -----------------------------
STUDENT_NAME = "Lavanya Singh"
ROLL_NUMBER = "MS2026013"
GITHUB_URL = "https://github.com/LAVANYASINGH15"
# ----------------------------------------------------------------------

HERE = os.path.dirname(os.path.abspath(__file__))
SQL_DIR = os.path.join(HERE, "..", "database")
OUT = os.path.join(HERE, "Alumni_Details_Update_DB_Design.pdf")

NAVY = colors.HexColor("#14263a")
ACCENT = colors.HexColor("#1c4f8c")
SOFT = colors.HexColor("#e4edf8")
LINE = colors.HexColor("#8794a3")

ss = getSampleStyleSheet()
H1 = ParagraphStyle("H1", parent=ss["Heading1"], fontName="Helvetica-Bold", fontSize=16, textColor=NAVY, spaceAfter=6)
H2 = ParagraphStyle("H2", parent=ss["Heading2"], fontName="Helvetica-Bold", fontSize=12, textColor=ACCENT, spaceBefore=8, spaceAfter=4)
BODY = ParagraphStyle("B", parent=ss["BodyText"], fontName="Helvetica", fontSize=9.5, leading=13)
SMALL = ParagraphStyle("S", parent=BODY, fontSize=8.3, leading=10.5)
CELL = ParagraphStyle("C", parent=BODY, fontSize=8, leading=10)
CELLB = ParagraphStyle("CB", parent=CELL, fontName="Helvetica-Bold", textColor=colors.white)
TITLE = ParagraphStyle("T", parent=H1, fontSize=24, leading=28, spaceAfter=10)


# ------------------------- diagram helpers -------------------------
def draw_box(c, x, y_top, w, title, rows, stereotype=None, row_h=11):
    """Draws a UML-style box; returns (x, y_bottom, w, h)."""
    head_h = 24 if stereotype else 16
    h = head_h + row_h * max(len(rows), 1) + 6
    y = y_top - h
    c.setFillColor(colors.white)
    c.setStrokeColor(NAVY)
    c.setLineWidth(1)
    c.rect(x, y, w, h, fill=1, stroke=1)
    c.setFillColor(SOFT)
    c.rect(x, y_top - head_h, w, head_h, fill=1, stroke=1)
    c.setFillColor(NAVY)
    if stereotype:
        c.setFont("Helvetica-Oblique", 7)
        c.drawCentredString(x + w / 2, y_top - 9, stereotype)
        c.setFont("Helvetica-Bold", 9)
        c.drawCentredString(x + w / 2, y_top - 20, title)
    else:
        c.setFont("Helvetica-Bold", 9)
        c.drawCentredString(x + w / 2, y_top - 12, title)
    c.setFont("Helvetica", 7.6)
    ty = y_top - head_h - 9
    for r in rows:
        if r.startswith("PK "):
            c.setFont("Helvetica-Bold", 7.6)
        elif r.startswith("FK "):
            c.setFont("Helvetica-Oblique", 7.6)
        else:
            c.setFont("Helvetica", 7.6)
        c.drawString(x + 5, ty, r)
        ty -= row_h
    return x, y, w, h


def line(c, pts, dashed=False):
    c.setStrokeColor(LINE)
    c.setLineWidth(1)
    c.setDash(3, 2) if dashed else c.setDash()
    p = c.beginPath()
    p.moveTo(*pts[0])
    for pt in pts[1:]:
        p.lineTo(*pt)
    c.drawPath(p, stroke=1, fill=0)
    c.setDash()


def label(c, x, y, text, size=7.5, bold=False, align="left"):
    c.setFillColor(NAVY)
    c.setFont("Helvetica-Bold" if bold else "Helvetica", size)
    if align == "center":
        c.drawCentredString(x, y, text)
    else:
        c.drawString(x, y, text)


class ClassDiagram(Flowable):
    W, H = 500, 345

    def wrap(self, aw, ah):
        return self.W, self.H

    def draw(self):
        c = self.canv
        top = self.H - 4
        stu = draw_box(c, 0, top, 130, "Student",
                       ["- rollNumber : String", "- firstName : String", "- lastName : String", "- email : String"])
        alu = draw_box(c, 185, top, 130, "Alumni",
                       ["- email : String", "- contactNumber : String"])
        usr = draw_box(c, 370, top, 130, "AppUser",
                       ["- email : String", "- role : Role"])
        rol = draw_box(c, 370, top - 95, 130, "Role", ["ADMIN", "ALUMNI"], stereotype="<<enumeration>>")
        edu = draw_box(c, 0, 150, 150, "AlumniEducation",
                       ["- degree : String", "- collegeName : String", "- joiningYear : int",
                        "- passingYear : int", "- address : String"])
        wrk = draw_box(c, 185, 150, 130, "AlumniOrganisation",
                       ["- position : String", "- joiningDate : Date", "- leavingDate : Date [0..1]"])
        org = draw_box(c, 370, 150, 130, "Organisation",
                       ["- name : String", "- address : String"])

        # Student 1 -- 1 Alumni
        ymid = top - 28
        line(c, [(130, ymid), (185, ymid)])
        label(c, 133, ymid + 3, "1"); label(c, 172, ymid + 3, "1")
        label(c, 157, ymid - 9, "is", align="center")
        # Alumni 0..1 -- 1 AppUser (linked by email, dashed)
        line(c, [(315, ymid), (370, ymid)], dashed=True)
        label(c, 318, ymid + 3, "0..1"); label(c, 360, ymid + 3, "1")
        label(c, 342, ymid - 9, "login by email", size=6.5, align="center")
        # AppUser -> Role
        line(c, [(435, usr[1]), (435, rol[1] + rol[3])])
        # Alumni 1 -- 0..* AlumniEducation
        line(c, [(215, alu[1]), (215, 232), (75, 232), (75, edu[1] + edu[3])])
        label(c, 218, alu[1] - 11, "1"); label(c, 79, edu[1] + edu[3] + 4, "0..*")
        label(c, 145, 235, "has qualifications", size=6.5, align="center")
        # Alumni 1 -- 0..* AlumniOrganisation
        line(c, [(250, alu[1]), (250, wrk[1] + wrk[3])])
        label(c, 253, alu[1] - 11, "1"); label(c, 253, wrk[1] + wrk[3] + 4, "0..*")
        label(c, 253, (alu[1] + wrk[1] + wrk[3]) / 2, "worked / works at", size=6.5)
        # Organisation 1 -- 0..* AlumniOrganisation
        yo = wrk[1] + wrk[3] - 22
        line(c, [(370, yo), (315, yo)])
        label(c, 345, yo + 3, "1"); label(c, 318, yo + 3, "0..*")
        label(c, 342, yo - 9, "employs", size=6.5, align="center")

        c.setFont("Helvetica-Oblique", 7.5)
        c.setFillColor(LINE)
        c.drawString(0, 18, "Conceptual model: only the classes needed for Alumni Details Update (Academic-ERP).")
        c.drawString(0, 8, "AlumniOrganisation is the association class between Alumni and Organisation.")


class SchemaDiagram(Flowable):
    W, H = 500, 372

    def wrap(self, aw, ah):
        return self.W, self.H

    def draw(self):
        c = self.canv
        top = self.H - 2
        stu = draw_box(c, 0, top, 120, "students",
                       ["PK student_id : BIGINT", "roll_number : VARCHAR(50) UQ", "first_name : VARCHAR(100)",
                        "last_name : VARCHAR(100)", "email : VARCHAR(150) UQ"], row_h=10.5)
        alu = draw_box(c, 190, top, 135, "alumni",
                       ["PK id : BIGINT", "email : VARCHAR(150) UQ", "contact_number : VARCHAR(20)",
                        "FK student_id : BIGINT UQ"], row_h=10.5)
        usr = draw_box(c, 385, top, 115, "app_user",
                       ["PK id : BIGINT", "email : VARCHAR(150) UQ", "user_role : VARCHAR(20)", "  CHECK ADMIN|ALUMNI"], row_h=10.5)
        edu = draw_box(c, 0, 200, 150, "alumni_education",
                       ["PK id : BIGINT", "FK alumni_id : BIGINT", "degree : VARCHAR(100)", "college_name : VARCHAR(150)",
                        "joining_year : INT", "passing_year : INT", "address : VARCHAR(255)",
                        "UQ(alumni_id,degree,college_name,", "      passing_year)",
                        "CHECK passing_year>=joining_year"], row_h=10.5)
        wrk = draw_box(c, 175, 200, 160, "alumni_organisation",
                       ["PK id : BIGINT", "FK organisation_id : BIGINT", "FK alumni_id : BIGINT",
                        "position_title : VARCHAR(100)", "joining_date : DATE", "leaving_date : DATE NULL",
                        "UQ(alumni_id,organisation_id,", "      position_title,joining_date)",
                        "CHECK leaving_date IS NULL OR", "      leaving_date>=joining_date"], row_h=10.5)
        org = draw_box(c, 385, 200, 115, "organisations",
                       ["PK id : BIGINT", "name : VARCHAR(150) UQ", "address : VARCHAR(255)"], row_h=10.5)

        ym = top - 30
        line(c, [(120, ym), (190, ym)]); label(c, 123, ym + 3, "1"); label(c, 178, ym + 3, "1")
        label(c, 155, ym - 9, "ON DELETE RESTRICT", size=5.8, align="center")
        line(c, [(325, ym), (385, ym)], dashed=True); label(c, 328, ym + 3, "0..1"); label(c, 375, ym + 3, "1")
        label(c, 355, ym - 9, "same email (no FK)", size=5.8, align="center")
        line(c, [(215, alu[1]), (215, 255), (75, 255), (75, edu[1] + edu[3])])
        label(c, 218, alu[1] - 11, "1"); label(c, 79, edu[1] + edu[3] + 4, "*")
        label(c, 145, 258, "ON DELETE CASCADE", size=5.8, align="center")
        line(c, [(270, alu[1]), (270, wrk[1] + wrk[3])]); label(c, 273, alu[1] - 11, "1"); label(c, 273, wrk[1] + wrk[3] + 4, "*")
        label(c, 273, (alu[1] + wrk[1] + wrk[3]) / 2, "ON DELETE CASCADE", size=5.8)
        yo = wrk[1] + wrk[3] - 30
        line(c, [(385, yo), (335, yo)]); label(c, 372, yo + 3, "1"); label(c, 338, yo + 3, "*")
        label(c, 360, yo - 9, "ON DELETE", size=5.8, align="center"); label(c, 360, yo - 16, "RESTRICT", size=5.8, align="center")
        c.setFont("Helvetica-Oblique", 7.5); c.setFillColor(LINE)
        c.drawString(0, 6, "Logical model produced by the OR mapping below. PK = primary key, FK = foreign key, UQ = unique.")


def mapping_table(rows, widths, header):
    data = [[Paragraph(h, CELLB) for h in header]]
    for r in rows:
        data.append([Paragraph(str(x), CELL) for x in r])
    t = Table(data, colWidths=widths, repeatRows=1)
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#c4ccd6")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#f4f7fa")]),
        ("TOPPADDING", (0, 0), (-1, -1), 3), ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
    ]))
    return t


def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 7.5)
    canvas.setFillColor(LINE)
    canvas.drawString(18 * mm, 10 * mm, "Alumni Details Update (8.3) - Database Design")
    canvas.drawRightString(A4[0] - 18 * mm, 10 * mm, "Page %d" % doc.page)
    canvas.restoreState()


def sql_block(filename):
    with open(os.path.join(SQL_DIR, filename), encoding="utf-8") as fh:
        text = fh.read().replace("\t", "    ")
    return Preformatted(text, ParagraphStyle("code", fontName="Courier", fontSize=6.6, leading=8.1))


def build():
    doc = SimpleDocTemplate(OUT, pagesize=A4, leftMargin=18 * mm, rightMargin=18 * mm,
                            topMargin=16 * mm, bottomMargin=16 * mm,
                            title="Alumni Details Update - Database Design", author=STUDENT_NAME)
    s = []

    # ---- cover ----
    s += [Spacer(1, 40 * mm), Paragraph("Alumni Details Update", TITLE),
          Paragraph("Enterprise Software Development - Mini Project (Topic 8.3)", H2),
          Paragraph("Deliverable 2: Database Design", H2), Spacer(1, 10 * mm)]
    cover = Table([["Student", STUDENT_NAME], ["Roll number", ROLL_NUMBER],
                   ["Reference design", "Academic-ERP"], ["GitHub repository", GITHUB_URL]],
                  colWidths=[40 * mm, 120 * mm])
    cover.setStyle(TableStyle([("FONT", (0, 0), (0, -1), "Helvetica-Bold", 10), ("FONT", (1, 0), (1, -1), "Helvetica", 10),
                               ("LINEBELOW", (0, 0), (-1, -1), 0.4, colors.HexColor("#c4ccd6")),
                               ("TOPPADDING", (0, 0), (-1, -1), 6), ("BOTTOMPADDING", (0, 0), (-1, -1), 6)]))
    s += [cover, Spacer(1, 10 * mm),
          Paragraph("<b>Functionality covered.</b> An alumnus signs in with Google and updates contact information and "
                    "educational qualifications, and adds, updates or deletes the organisations worked or working for "
                    "(chosen from a drop-down of organisations). An administrator registers alumni and maintains the "
                    "organisation list. Roles: ADMIN and ALUMNI (RBAC).", BODY),
          Spacer(1, 4 * mm),
          Paragraph("<b>Contents.</b> 1. Conceptual design (class diagram) &nbsp; 2. Logical design (OR mapping) &nbsp; "
                    "3. Implementation design (create_ / alter_ / insert_ scripts).", BODY),
          PageBreak()]

    # ---- 1 conceptual ----
    s += [Paragraph("1. Conceptual design - class diagram", H1),
          Paragraph("Only the classes needed for this functionality are modelled. Student is included because every "
                    "Alumni <i>is</i> a former Student in the Academic-ERP design; the rest of Academic-ERP "
                    "(courses, hostel, placement, ...) is intentionally left out.", BODY),
          Spacer(1, 4 * mm), ClassDiagram(), Spacer(1, 3 * mm),
          Paragraph("Design decisions", H2)]
    for t in [
        "<b>AlumniOrganisation</b> is an association class: the many-to-many between Alumni and Organisation carries its "
        "own data (position, joining date, leaving date), and the same alumnus may work at the same organisation more than once.",
        "<b>leavingDate is optional.</b> An empty leaving date means the alumnus currently works there, so no separate "
        "\"is current\" flag can ever contradict the dates.",
        "<b>Organisation is master data</b> owned by the administrator, so the alumnus picks from a drop-down instead of "
        "typing free text. This prevents spelling variants of the same employer.",
        "<b>AppUser / Role</b> keep authorisation (RBAC) separate from the domain model. Google proves identity; the "
        "application decides the role by looking up the verified email.",
    ]:
        s.append(Paragraph("&bull; " + t, BODY))
    s.append(PageBreak())

    # ---- 2 logical ----
    s += [Paragraph("2. Logical design - object-relational mapping", H1),
          Paragraph("Each class becomes a table; each attribute a column; associations become foreign keys. Surrogate "
                    "BIGINT auto-increment keys are used so natural attributes (email, roll number) can change without "
                    "cascading updates, while natural keys are still protected with UNIQUE constraints.", BODY),
          Spacer(1, 3 * mm), SchemaDiagram(), Spacer(1, 3 * mm)]
    s.append(Paragraph("Class to table mapping", H2))
    s.append(mapping_table([
        ["Student", "students", "id -> student_id (PK); rollNumber -> roll_number (UQ); firstName, lastName, email (UQ)"],
        ["Alumni", "alumni", "id (PK); email (UQ); contactNumber -> contact_number; association to Student -> student_id (FK, UQ)"],
        ["AlumniEducation", "alumni_education", "id (PK); degree, collegeName -> college_name, joiningYear, passingYear, address; association to Alumni -> alumni_id (FK)"],
        ["Organisation", "organisations", "id (PK); name (UQ); address"],
        ["AlumniOrganisation", "alumni_organisation", "id (PK); position -> position_title; joiningDate, leavingDate (nullable); associations -> alumni_id (FK), organisation_id (FK)"],
        ["AppUser (+ Role enum)", "app_user", "id (PK); email (UQ); role -> user_role stored as text ('ADMIN' | 'ALUMNI') with a CHECK constraint"],
    ], [34 * mm, 34 * mm, 106 * mm], ["Class", "Table", "Attribute / association mapping"]))
    s.append(Paragraph("Relationship mapping", H2))
    s.append(mapping_table([
        ["Student 1 - 1 Alumni", "FK alumni.student_id with UNIQUE (one-to-one)", "RESTRICT: a student with an alumni record cannot be deleted"],
        ["Alumni 1 - * AlumniEducation", "FK alumni_education.alumni_id (one-to-many)", "CASCADE: removing an alumnus removes their qualifications"],
        ["Alumni 1 - * AlumniOrganisation", "FK alumni_organisation.alumni_id", "CASCADE"],
        ["Organisation 1 - * AlumniOrganisation", "FK alumni_organisation.organisation_id", "RESTRICT: an organisation in use cannot be deleted"],
        ["Alumni 0..1 - 1 AppUser", "Linked by email (no FK, kept loose on purpose)", "Admin accounts exist in app_user without an alumni row"],
    ], [52 * mm, 66 * mm, 56 * mm], ["Association", "Mapping", "Delete behaviour"]))
    s.append(Paragraph("Normalisation and integrity", H2))
    for t in [
        "Third normal form: every non-key column depends only on its table's key; organisation name and address live once in "
        "organisations, not repeated on each work record.",
        "Business rules enforced in the database as well as the application: passing_year >= joining_year; "
        "leaving_date IS NULL OR leaving_date >= joining_date; no duplicate qualification or work entry per alumnus.",
    ]:
        s.append(Paragraph("&bull; " + t, BODY))
    s.append(PageBreak())

    # ---- 3 implementation ----
    s += [Paragraph("3. Implementation design - database scripts", H1),
          Paragraph("Scripts follow the class convention and are run in this order on MySQL 8:", BODY),
          Paragraph("<b>create_alumni_erp.sql</b> (database, tables, primary keys, unique keys) &rarr; "
                    "<b>alter_alumni_erp.sql</b> (foreign keys, check constraints, composite uniqueness) &rarr; "
                    "<b>insert_alumni_erp.sql</b> (seed data). Tables are created before the foreign keys that link them, so "
                    "creation order never matters and each script can be re-read on its own.", BODY),
          Paragraph("Best practices applied: lower_snake_case names; explicit named constraints (pk_, uq_, fk_, ck_); "
                    "InnoDB and utf8mb4; NOT NULL by default; ON DELETE behaviour chosen per relationship; "
                    "no reserved words as column names (ERD column <i>position</i> is stored as position_title).", BODY)]
    for name in ["create_alumni_erp.sql", "alter_alumni_erp.sql", "insert_alumni_erp.sql"]:
        s.append(PageBreak())
        s.append(Paragraph(name, H2))
        s.append(sql_block(name))

    doc.build(s, onFirstPage=footer, onLaterPages=footer)
    print("written", OUT)


if __name__ == "__main__":
    build()
