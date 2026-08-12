/**
 * 仅打印标签预览区域（不含浏览器页眉标题/日期、不含弹窗外其他内容）
 */
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】打印仅输出预览铭牌-----------
const LABEL_PRINT_CSS = `
@page { margin: 0; size: auto; }
html, body {
  margin: 0;
  padding: 0;
  background: #fff;
  -webkit-print-color-adjust: exact !important;
  print-color-adjust: exact !important;
  color-adjust: exact !important;
}
body {
  display: flex;
  justify-content: center;
  align-items: flex-start;
}
* {
  -webkit-print-color-adjust: exact !important;
  print-color-adjust: exact !important;
  color-adjust: exact !important;
}
.label-card {
  background: #fff;
  border: none !important;
  outline: none !important;
  box-sizing: border-box;
  padding: 8px;
  overflow: hidden;
  color: #1f1f1f;
  box-shadow: none !important;
  margin: 0 !important;
}
.label-name {
  font-weight: 700;
  line-height: 1.25;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.label-qr { margin: 4px 0; display: flex; justify-content: center; }
.label-code, .label-loc {
  line-height: 1.25;
  color: #434343;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.kv {
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.kv em {
  font-style: normal;
  color: #8c8c8c;
  margin-right: 6px;
}
.style-simple {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}
.style-split {
  display: flex;
  align-items: center;
  gap: 8px;
}
.style-split .split-left { flex: 1; min-width: 0; text-align: left; }
.style-split .split-right { flex-shrink: 0; }
.style-badge { padding: 0; display: flex; flex-direction: column; }
.style-badge .badge-header {
  color: #fff !important;
  text-align: center;
  font-weight: 700;
  font-size: 12px;
  padding: 6px 8px;
  flex-shrink: 0;
  letter-spacing: 2px;
}
.style-badge .badge-body {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  min-height: 0;
}
.style-badge .badge-info { flex: 1; min-width: 0; text-align: left; }
.style-badge .badge-qr { flex-shrink: 0; }
.style-warn { padding: 0; display: flex; flex-direction: column; }
.style-warn .warn-header {
  color: #fff !important;
  text-align: center;
  font-weight: 700;
  font-size: 12px;
  padding: 6px 8px;
}
.style-warn .warn-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8px;
  gap: 6px;
  text-align: center;
}
.style-warn .scan-tip { color: #8c8c8c; margin-top: 2px; }
.style-card {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 6px;
}
.style-card .card-inner {
  width: 100%;
  height: 100%;
  border: 2px solid;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 8px;
  box-sizing: border-box;
  position: relative;
}
.style-card .card-tag {
  position: absolute;
  top: 6px;
  left: 6px;
  color: #fff !important;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
}
.style-plain {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}
`;

function pickBgColor(src: HTMLElement, fallback = '#1890ff'): string {
  const attr = src.getAttribute('style') || '';
  const inlineMatch = attr.match(/background(?:-color)?\s*:\s*([^;]+)/i);
  if (inlineMatch?.[1]) {
    const raw = inlineMatch[1].trim();
    const hex = raw.match(/#([0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})\b/);
    if (hex) return hex[0];
    const rgb = raw.match(/rgba?\(\s*\d+\s*,\s*\d+\s*,\s*\d+(?:\s*,\s*[\d.]+)?\s*\)/);
    if (rgb) return rgb[0];
  }
  if (src.style.backgroundColor && src.style.backgroundColor !== 'transparent') {
    return src.style.backgroundColor;
  }
  const computed = getComputedStyle(src).backgroundColor;
  if (computed && computed !== 'rgba(0, 0, 0, 0)' && computed !== 'transparent') {
    return computed;
  }
  return fallback;
}

function forcePrintBg(node: HTMLElement, color: string) {
  node.style.setProperty('background', color, 'important');
  node.style.setProperty('background-color', color, 'important');
  node.style.setProperty('color', '#fff', 'important');
  node.style.setProperty('-webkit-print-color-adjust', 'exact', 'important');
  node.style.setProperty('print-color-adjust', 'exact', 'important');
  node.style.setProperty('color-adjust', 'exact', 'important');
}

function escapeXml(text: string) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

/** 用 SVG 实心底色替换彩色条，避免浏览器打印丢掉 background */
function replaceHeaderWithSvg(node: HTMLElement, color: string) {
  const text = escapeXml((node.textContent || '').trim() || '设备铭牌');
  const h = Math.max(28, Math.round(node.getBoundingClientRect?.().height || 28));
  const wrap = document.createElement('div');
  wrap.className = node.className;
  wrap.setAttribute(
    'style',
    `position:relative;width:100%;height:${h}px;flex-shrink:0;line-height:0;overflow:hidden;`
  );
  wrap.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="100%" height="${h}" preserveAspectRatio="none" style="display:block;width:100%;height:${h}px;">
  <rect width="100%" height="100%" fill="${color}"/>
  <text x="50%" y="50%" fill="#ffffff" font-size="12" font-weight="700" letter-spacing="2"
    text-anchor="middle" dominant-baseline="central" style="font-family: sans-serif;">${text}</text>
</svg>`;
  node.replaceWith(wrap);
}

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】按选择器打印标签-----------
/** 按 CSS 选择器打印标签预览（如 `.label-card`） */
export function printLabelBySelector(selector: string) {
  const el = document.querySelector(selector) as HTMLElement | null;
  if (!el) return;
  const prevId = el.id;
  const tempId = prevId || `label-print-${Date.now()}`;
  if (!prevId) el.id = tempId;
  try {
    printLabelArea(tempId);
  } finally {
    if (!prevId) el.removeAttribute('id');
  }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】按选择器打印标签-----------

export function printLabelArea(domId: string) {
  const el = document.getElementById(domId);
  if (!el) return;

  const clone = el.cloneNode(true) as HTMLElement;
  const srcCanvases = el.querySelectorAll('canvas');
  const dstCanvases = clone.querySelectorAll('canvas');
  srcCanvases.forEach((canvas, idx) => {
    const target = dstCanvases[idx];
    if (!target || !target.parentNode) return;
    try {
      const img = document.createElement('img');
      img.src = canvas.toDataURL('image/png');
      img.alt = 'qrcode';
      const cs = window.getComputedStyle(canvas);
      img.style.width = cs.width;
      img.style.height = cs.height;
      img.style.display = 'block';
      target.parentNode.replaceChild(img, target);
    } catch {
      // ignore canvas tainted errors
    }
  });

  const width = el.style.width || getComputedStyle(el).width;
  const height = el.style.height || getComputedStyle(el).height;
  clone.style.width = width;
  clone.style.height = height;
  clone.style.boxShadow = 'none';
  clone.style.margin = '0';
  clone.style.border = 'none';
  clone.style.outline = 'none';

  const colorSelectors = '.badge-header, .warn-header, .card-tag';
  const srcColored = el.querySelectorAll(colorSelectors);
  // 先收集颜色，再替换节点（替换后 NodeList 会变）
  const coloredNodes = Array.from(clone.querySelectorAll(colorSelectors)) as HTMLElement[];
  coloredNodes.forEach((node, i) => {
    const src = srcColored[i] as HTMLElement | undefined;
    if (!src) return;
    const color = pickBgColor(src);
    if (node.classList.contains('card-tag')) {
      forcePrintBg(node, color);
    } else {
      replaceHeaderWithSvg(node, color);
    }
  });

  const iframe = document.createElement('iframe');
  iframe.setAttribute('title', 'label-print');
  iframe.style.cssText = 'position:fixed;right:0;bottom:0;width:0;height:0;border:0;opacity:0;';
  document.body.appendChild(iframe);

  const doc = iframe.contentDocument || iframe.contentWindow?.document;
  if (!doc) {
    document.body.removeChild(iframe);
    return;
  }

  const prevTitle = document.title;
  document.title = ' ';

  doc.open();
  doc.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title></title>
<style>${LABEL_PRINT_CSS}</style></head>
<body>${clone.outerHTML}</body></html>`);
  doc.close();

  // card-tag 再强制一次
  doc.querySelectorAll('.card-tag').forEach((node, i) => {
    const srcList = el.querySelectorAll('.card-tag');
    const src = srcList[i] as HTMLElement | undefined;
    if (src && node instanceof HTMLElement) {
      forcePrintBg(node, pickBgColor(src));
    }
  });

  const win = iframe.contentWindow;
  const cleanup = () => {
    document.title = prevTitle;
    if (iframe.parentNode) iframe.parentNode.removeChild(iframe);
  };

  const doPrint = () => {
    try {
      win?.focus();
      win?.print();
    } finally {
      setTimeout(cleanup, 300);
    }
  };

  const imgs = Array.from(doc.images || []);
  if (!imgs.length) {
    setTimeout(doPrint, 80);
    return;
  }
  let left = imgs.length;
  imgs.forEach((img) => {
    if (img.complete) {
      left -= 1;
      if (left <= 0) setTimeout(doPrint, 80);
    } else {
      img.onload = img.onerror = () => {
        left -= 1;
        if (left <= 0) setTimeout(doPrint, 80);
      };
    }
  });
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】打印仅输出预览铭牌-----------
