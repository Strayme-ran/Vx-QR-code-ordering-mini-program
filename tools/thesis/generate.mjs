import fs from "node:fs";
import path from "node:path";
import {
  AlignmentType,
  BorderStyle,
  Document,
  Footer,
  Header,
  HeadingLevel,
  Packer,
  PageNumber,
  Paragraph,
  Table,
  TableCell,
  TableOfContents,
  TableRow,
  TextRun,
  UnderlineType,
  WidthType,
} from "docx";
import ExcelJS from "exceljs";

const projectRoot = path.resolve(process.cwd(), "..", "..");
const specPath = path.join(projectRoot, "2026届本科毕业论文写作规范及归档要求.md");
const thesisPath = path.join(projectRoot, "2207440129_周浩然_论文初稿.md");
const outDocxPath = path.join(projectRoot, "2207440129_周浩然_论文格式统一版.docx");
const outXlsxPath = path.join(projectRoot, "2207440129_周浩然_格式修订说明.xlsx");
const outRisPath = path.join(projectRoot, "2207440129_周浩然_参考文献.ris");

const thesisRaw = fs.readFileSync(thesisPath, "utf8");
const specRaw = fs.readFileSync(specPath, "utf8");

function mmToTwip(mm) {
  return Math.round((mm / 25.4) * 1440);
}

const PAGE = {
  margin: {
    top: mmToTwip(25),
    bottom: mmToTwip(25),
    left: mmToTwip(25),
    right: mmToTwip(25),
    header: mmToTwip(15),
    footer: mmToTwip(15),
  },
};

function normalizeLines(md) {
  return md.replace(/\r\n/g, "\n").split("\n");
}

function isTocLine(line) {
  return /^\[.*\]\(#_Toc\d+\)\s*$/.test(line.trim());
}

function parseMarkdownToBlocks(md) {
  const lines = normalizeLines(md);
  const blocks = [];
  let i = 0;

  while (i < lines.length) {
    const line = lines[i];
    if (line.trim() === "") {
      i += 1;
      continue;
    }

    if (line.startsWith("### ")) {
      blocks.push({ type: "h3", text: line.slice(4).trim() });
      i += 1;
      continue;
    }
    if (line.startsWith("## ")) {
      blocks.push({ type: "h2", text: line.slice(3).trim() });
      i += 1;
      continue;
    }
    if (line.startsWith("# ")) {
      blocks.push({ type: "h1", text: line.slice(2).trim() });
      i += 1;
      continue;
    }

    if (line.trim() === "目 录") {
      blocks.push({ type: "toc_title", text: "目 录" });
      i += 1;
      while (i < lines.length && (lines[i].trim() === "" || isTocLine(lines[i]))) {
        i += 1;
      }
      continue;
    }

    if (line.trim().startsWith("|") && lines[i + 1] && lines[i + 1].trim().startsWith("|")) {
      const tableLines = [];
      while (i < lines.length && lines[i].trim().startsWith("|")) {
        tableLines.push(lines[i]);
        i += 1;
      }
      blocks.push({ type: "table_md", lines: tableLines });
      continue;
    }

    const paraLines = [line];
    i += 1;
    while (i < lines.length && lines[i].trim() !== "") {
      if (lines[i].startsWith("#") || lines[i].trim() === "目 录") break;
      if (lines[i].trim().startsWith("|") && lines[i + 1] && lines[i + 1].trim().startsWith("|")) break;
      paraLines.push(lines[i]);
      i += 1;
    }
    blocks.push({ type: "p", text: paraLines.join("\n").trim() });
  }

  return blocks;
}

function parseTable(tableLines) {
  const rows = tableLines
    .map((l) => l.trim())
    .filter((l) => l.startsWith("|"))
    .map((l) => l.replace(/^\|/, "").replace(/\|$/, ""));
  const cells = rows.map((r) => r.split("|").map((c) => c.trim()));
  const filtered = [];
  for (const r of cells) {
    if (r.every((c) => /^-+$/.test(c))) continue;
    filtered.push(r);
  }
  const colCount = Math.max(...filtered.map((r) => r.length));
  return filtered.map((r) => {
    const out = r.slice();
    while (out.length < colCount) out.push("");
    return out;
  });
}

function createParagraph(text, opts = {}) {
  const runs = [];
  const parts = text.split("\n");
  parts.forEach((p, idx) => {
    if (idx > 0) runs.push(new TextRun({ break: 1 }));
    runs.push(
      new TextRun({
        text: p,
        font: "宋体",
        size: 21,
      }),
    );
  });
  return new Paragraph({
    children: runs,
    spacing: { before: 0, after: 120, line: 360, lineRule: "auto" },
    ...opts,
  });
}

function createHeading(text, level) {
  const map = {
    1: { heading: HeadingLevel.HEADING_1, size: 28 },
    2: { heading: HeadingLevel.HEADING_2, size: 24 },
    3: { heading: HeadingLevel.HEADING_3, size: 21 },
  };
  const cfg = map[level];
  return new Paragraph({
    heading: cfg.heading,
    children: [
      new TextRun({
        text,
        bold: true,
        font: "黑体",
        size: cfg.size,
      }),
    ],
    spacing: { before: 0, after: 200, line: 360, lineRule: "auto" },
  });
}

function createTableFromMd(tableLines) {
  const data = parseTable(tableLines);
  const rows = data.map((row, rowIdx) => {
    return new TableRow({
      children: row.map((cell) => {
        const bold = rowIdx === 0;
        return new TableCell({
          width: { size: 100 / row.length, type: WidthType.PERCENTAGE },
          children: [
            new Paragraph({
              children: [
                new TextRun({
                  text: cell,
                  bold,
                  font: "宋体",
                  size: 21,
                }),
              ],
              alignment: AlignmentType.CENTER,
              spacing: { before: 0, after: 0, line: 360, lineRule: "auto" },
            }),
          ],
        });
      }),
    });
  });
  return new Table({
    width: { size: 100, type: WidthType.PERCENTAGE },
    borders: {
      top: { style: BorderStyle.SINGLE, size: 8, color: "000000" },
      bottom: { style: BorderStyle.SINGLE, size: 8, color: "000000" },
      left: { style: BorderStyle.NONE, size: 0, color: "000000" },
      right: { style: BorderStyle.NONE, size: 0, color: "000000" },
      insideHorizontal: { style: BorderStyle.SINGLE, size: 6, color: "000000" },
      insideVertical: { style: BorderStyle.NONE, size: 0, color: "000000" },
    },
    rows,
  });
}

function isCaptionText(text) {
  const t = String(text || "").trim();
  if (!t) return false;
  if (/^(表|图)\s*\d+(-\d+)?/.test(t)) return true;
  if (/^_\[(表|图)\s*\d+(-\d+)?/.test(t)) return true;
  return false;
}

function splitSections(md) {
  const idxZh = md.indexOf("# 摘 要");
  const idxBody = md.indexOf("# 1 引言");
  if (idxZh === -1 || idxBody === -1) {
    return { front: md, abs: "", body: "" };
  }
  const front = md.slice(0, idxZh).trim();
  const abs = md.slice(idxZh, idxBody).trim();
  const body = md.slice(idxBody).trim();
  return { front, abs, body };
}

function needsExpansion(text) {
  const t = text.replace(/\s+/g, "");
  return t.length > 0 && t.length < 200;
}

function buildDoc(md) {
  const { front, abs, body } = splitSections(md);
  const frontBlocks = parseMarkdownToBlocks(front);
  const absBlocks = parseMarkdownToBlocks(abs);
  const bodyBlocks = parseMarkdownToBlocks(body);

  const makeChildren = (blocks, insertExpansionHints) => {
    const children = [];
    let lastHeading = null;
    for (const b of blocks) {
      if (b.type === "h1") {
        lastHeading = b.text;
        children.push(createHeading(b.text, 1));
        continue;
      }
      if (b.type === "h2") {
        lastHeading = b.text;
        children.push(createHeading(b.text, 2));
        continue;
      }
      if (b.type === "h3") {
        lastHeading = b.text;
        children.push(createHeading(b.text, 3));
        continue;
      }
      if (b.type === "toc_title") {
        children.push(createHeading("目 录", 1));
        children.push(
          new Paragraph({
            children: [
              new TableOfContents(""),
            ],
          }),
        );
        continue;
      }
      if (b.type === "table_md") {
        children.push(createTableFromMd(b.lines));
        children.push(new Paragraph({ text: "" }));
        continue;
      }
      if (b.type === "p") {
        if (insertExpansionHints && needsExpansion(b.text) && lastHeading) {
          children.push(
            new Paragraph({
              children: [
                new TextRun({
                  text: `【待扩展：本节内容偏少，建议补充“相关研究/数据来源/对比分析/关键指标与结果讨论”。】`,
                  color: "C00000",
                  font: "宋体",
                  size: 21,
                }),
              ],
              spacing: { before: 0, after: 120, line: 360, lineRule: "auto" },
            }),
          );
        }
        if (isCaptionText(b.text)) {
          children.push(
            createParagraph(b.text, {
              alignment: AlignmentType.CENTER,
              indent: { firstLine: 0 },
              spacing: { before: 0, after: 120, line: 360, lineRule: "auto" },
            }),
          );
        } else {
          children.push(createParagraph(b.text, { indent: { firstLine: 420 } }));
        }
      }
    }
    return children;
  };

  const headerText = "武汉生物工程学院学士学位论文（设计）";
  const header = new Header({
    children: [
      new Paragraph({
        alignment: AlignmentType.RIGHT,
        children: [
          new TextRun({
            text: headerText,
            italics: true,
            underline: { type: UnderlineType.SINGLE },
            font: "宋体",
            size: 18,
          }),
        ],
      }),
    ],
  });

  const footerRoman = new Footer({
    children: [
      new Paragraph({
        alignment: AlignmentType.CENTER,
        children: [
          new TextRun({ children: [PageNumber.CURRENT], font: "宋体", size: 18 }),
        ],
      }),
    ],
  });

  const footerArabic = new Footer({
    children: [
      new Paragraph({
        alignment: AlignmentType.CENTER,
        children: [
          new TextRun({ children: [PageNumber.CURRENT], font: "宋体", size: 18 }),
        ],
      }),
    ],
  });

  return new Document({
    sections: [
      {
        properties: {
          page: PAGE,
        },
        children: makeChildren(frontBlocks, false),
      },
      {
        properties: {
          page: PAGE,
          pageNumberStart: 1,
        },
        headers: {
          default: new Header({ children: [] }),
        },
        footers: {
          default: footerRoman,
        },
        children: makeChildren(absBlocks, false),
      },
      {
        properties: {
          page: PAGE,
          pageNumberStart: 1,
        },
        headers: {
          default: header,
        },
        footers: {
          default: footerArabic,
        },
        children: makeChildren(bodyBlocks, true),
      },
    ],
  });
}

function countApproxWords(text) {
  const cn = (text.match(/[\u4e00-\u9fff]/g) || []).length;
  const en = (text.match(/[A-Za-z0-9]+/g) || []).length;
  return { cn, en };
}

function extractReferenceLines(md) {
  const start = md.indexOf("# 参考文献");
  const end = md.indexOf("# 致 谢");
  if (start === -1 || end === -1 || end <= start) return [];
  const seg = md.slice(start, end);
  const lines = normalizeLines(seg);
  return lines
    .map((l) => l.trim())
    .filter((l) => /^\d+\.\s+/.test(l))
    .map((l) => l.replace(/^\d+\.\s+/, "").trim());
}

function splitAuthors(authorsRaw) {
  const a = String(authorsRaw || "").trim();
  if (!a) return [];
  const cleaned = a.replace(/[。．]\s*$/, "");
  const parts = cleaned.split(/[,\uFF0C]/).map((x) => x.trim()).filter(Boolean);
  if (parts.length === 0) return [cleaned];
  return parts;
}

function parseReferenceLine(line) {
  const raw = String(line || "").trim();
  const dotIdx = (() => {
    const idxs = [raw.indexOf("."), raw.indexOf("。"), raw.indexOf("．")].filter((x) => x >= 0);
    return idxs.length ? Math.min(...idxs) : -1;
  })();
  if (dotIdx === -1) {
    return { raw, type: "GEN", authors: [], title: raw, year: "", source: "", url: "" };
  }
  const authorsPart = raw.slice(0, dotIdx).trim();
  const restRaw = raw.slice(dotIdx + 1).trim();
  const rest = restRaw.replace(/\\\[/g, "[").replace(/\\\]/g, "]");
  const typeMatch = rest.match(/\[([A-Za-z/]+)\]/);
  const typeTag = typeMatch ? typeMatch[1] : "";
  const type = typeTag === "J" ? "JOUR" : typeTag === "D" ? "THES" : typeTag === "EB/OL" ? "ELEC" : "GEN";
  const title = typeMatch ? rest.slice(0, typeMatch.index).trim().replace(/[。．]\s*$/, "") : rest.replace(/[。．]\s*$/, "");
  const afterType = typeMatch ? rest.slice((typeMatch.index ?? 0) + typeMatch[0].length).trim() : "";
  const afterDot = afterType.startsWith(".") ? afterType.slice(1).trim() : afterType;
  const urlMatch = afterDot.match(/https?:\/\/\S+/);
  const url = urlMatch ? urlMatch[0].replace(/[。．]$/, "") : "";
  const yearMatch = afterDot.match(/(19|20)\d{2}/);
  const year = yearMatch ? yearMatch[0] : "";
  let source = "";
  if (type === "JOUR") {
    const m = afterDot.split(/[，,]/).map((x) => x.trim()).filter(Boolean);
    if (m.length > 0) source = m[0];
  } else if (type === "THES") {
    const m = afterDot.split(/[，,]/).map((x) => x.trim()).filter(Boolean);
    if (m.length > 0) source = m[0];
  } else if (type === "ELEC") {
    source = "";
  } else {
    const m = afterDot.split(/[，,]/).map((x) => x.trim()).filter(Boolean);
    if (m.length > 0) source = m[0];
  }
  return {
    raw,
    type,
    typeTag,
    authors: splitAuthors(authorsPart),
    title,
    source,
    year,
    url,
  };
}

function toRis(entries) {
  const lines = [];
  entries.forEach((e, idx) => {
    const id = idx + 1;
    lines.push(`TY  - ${e.type}`);
    lines.push(`ID  - ${id}`);
    e.authors.forEach((au) => lines.push(`AU  - ${au}`));
    if (e.title) lines.push(`TI  - ${e.title}`);
    if (e.type === "JOUR" && e.source) lines.push(`JO  - ${e.source}`);
    if (e.type === "THES" && e.source) lines.push(`PB  - ${e.source}`);
    if (e.year) lines.push(`PY  - ${e.year}`);
    if (e.url) lines.push(`UR  - ${e.url}`);
    lines.push("ER  - ");
    lines.push("");
  });
  return lines.join("\n");
}

function writeRisFromThesis(md) {
  const refLines = extractReferenceLines(md);
  const entries = refLines.map(parseReferenceLine);
  const ris = toRis(entries);
  fs.writeFileSync(outRisPath, ris);
  return { entriesCount: entries.length };
}

async function buildXlsx() {
  const wb = new ExcelJS.Workbook();
  const ws = wb.addWorksheet("格式修订说明");
  ws.columns = [
    { header: "序号", key: "id", width: 8 },
    { header: "问题", key: "issue", width: 50 },
    { header: "修改依据（规范章节）", key: "spec", width: 22 },
    { header: "修改结果", key: "result", width: 45 },
    { header: "待补充/待人工确认", key: "todo", width: 45 },
    { header: "优先级", key: "priority", width: 10 },
    { header: "建议完成日期", key: "date", width: 14 },
  ];
  ws.getRow(1).font = { bold: true };

  const today = "2026-03-11";
  const redFill = { type: "pattern", pattern: "solid", fgColor: { argb: "FFFFC7CE" } };

  const approx = countApproxWords(thesisRaw);
  const risInfo = writeRisFromThesis(thesisRaw);
  const items = [
    {
      issue: "生成可导入的 RIS 文献库，便于 NoteExpress/EndNote 管理引用",
      spec: "2.5 参考文献",
      result: `已生成 RIS：${path.basename(outRisPath)}（共 ${risInfo.entriesCount} 条）`,
      todo: "在 NoteExpress/EndNote 中导入 RIS，插入正文上标引用并按 GB/T 7714-2015 输出；完成后做 0 错误校验",
      priority: "高",
      date: today,
      pending: true,
    },
    {
      issue: "页面设置（A4、页边距、页眉页脚）与字号需要落到 Word 版式中",
      spec: "2.1/页边距；页眉页脚",
      result: "已生成 docx 并设置 A4 与 25mm 页边距、页眉页脚位置",
      todo: "打开 Word 后更新目录域、检查页眉下横线样式与页码格式是否完全符合模板",
      priority: "高",
      date: today,
      pending: true,
    },
    {
      issue: "目录需自动生成并与多级标题同步",
      spec: "2.2 目录",
      result: "docx 已插入目录控件（TableOfContents）",
      todo: "在 Word 中右键目录更新字段，确认包含到 1.1.1 三级标题",
      priority: "高",
      date: today,
      pending: true,
    },
    {
      issue: "文前页码需罗马数字，正文页码需阿拉伯数字并居中",
      spec: "2.1 页码",
      result: "已分节并重启页码",
      todo: "本工具未强制设置罗马页码格式，需在 Word 中确认/调整（I, II… 或 Ⅰ, Ⅱ…）",
      priority: "高",
      date: today,
      pending: true,
    },
    {
      issue: "参考文献需 GB/T 7714-2015 顺序编码，并与正文上标引用一一对应",
      spec: "2.5 参考文献",
      result: "参考文献数量已补齐到 15 条（含 3 条 EB/OL）",
      todo: `建议导入 ${path.basename(outRisPath)} 并用 NoteExpress/EndNote 插入正文上标引用后统一格式化校验`,
      priority: "高",
      date: today,
      pending: true,
    },
    {
      issue: "图表题注格式、编号需按章-序号，并符合三线表/图分辨率要求",
      spec: "2.6 图、表、公式",
      result: "docx 内已将 Markdown 表格统一为三线表样式（无左右边线，横线按粗细区分）",
      todo: "仍需补齐真实截图/矢量图并保证 ≥300dpi；表题/图题与跨页效果需在 Word 中最终核对",
      priority: "中",
      date: today,
      pending: true,
    },
    {
      issue: "正文建议 ≥1.5 万字，章节过短需标注扩展方向",
      spec: "1.5 正文",
      result: `当前估算：中文字符约 ${approx.cn}，英文词/数字约 ${approx.en}（仅粗略统计）`,
      todo: "若不足 1.5 万字，建议优先扩充：1.2 文献综述、4.1 总体结构、6 测试与结果分析（含对比与数据）",
      priority: "中",
      date: today,
      pending: true,
    },
    {
      issue: "附录需单独成页，内容包含流程图、接口清单、关键截图等归档材料",
      spec: "1.8/2.7 附录",
      result: "已新增“附录A：系统接口清单（节选）”",
      todo: "建议补充：接口完整清单、关键页面截图、数据库 E-R 图或表结构截图",
      priority: "中",
      date: today,
      pending: true,
    },
    {
      issue: "引用与查重/格式化工具验证",
      spec: "归档要求",
      result: "已输出可打印 docx 与修订说明表",
      todo: "需在 Word 样式窗格人工确认；NoteExpress/EndNote 格式化校验需在本机完成",
      priority: "高",
      date: today,
      pending: true,
    },
  ];

  items.forEach((it, idx) => {
    const row = ws.addRow({
      id: idx + 1,
      issue: it.issue,
      spec: it.spec,
      result: it.result,
      todo: it.todo,
      priority: it.priority,
      date: it.date,
    });
    row.alignment = { vertical: "top", wrapText: true };
    if (it.pending) {
      row.eachCell((c) => {
        if (c.colNumber === 5 || c.colNumber === 6 || c.colNumber === 7) {
          c.fill = redFill;
        }
      });
    }
  });

  await wb.xlsx.writeFile(outXlsxPath);
}

async function main() {
  const doc = buildDoc(thesisRaw);
  const buf = await Packer.toBuffer(doc);
  fs.writeFileSync(outDocxPath, buf);
  await buildXlsx();
  fs.writeFileSync(
    path.join(projectRoot, "tools", "thesis", "生成说明.txt"),
    `已生成：\n- ${outDocxPath}\n- ${outXlsxPath}\n- ${outRisPath}\n\n规范来源：\n- ${specPath}\n`,
  );
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});
