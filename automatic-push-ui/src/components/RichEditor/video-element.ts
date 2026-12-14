import { Boot, DomEditor, type IDomEditor } from "@wangeditor/editor";
import { h, type VNode } from "snabbdom";
import { i18n } from "@/locale";
import { isBlockedVideoUrl, openExternalVideo } from "@/utils/external-video";

type VideoElem = {
  src?: string;
  poster?: string;
  width?: string;
  height?: string;
};

function escapeAttr(value: string) {
  return value
    .replace(/&/g, "&amp;")
    .replace(/"/g, "&quot;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

function sizeAttr(name: string, value?: string) {
  if (!value || value === "auto") return "";
  return ` ${name}="${escapeAttr(value)}"`;
}

function withIframeSize(iframeHtml: string, width?: string, height?: string) {
  if (typeof DOMParser === "undefined") return iframeHtml;
  const doc = new DOMParser().parseFromString(iframeHtml, "text/html");
  const iframe = doc.querySelector("iframe");
  if (!iframe) return iframeHtml;
  iframe.setAttribute("width", width || "auto");
  iframe.setAttribute("height", height || "auto");
  return iframe.outerHTML;
}

const VIDEO_BOX: Record<string, string> = {
  display: "block",
  width: "100%",
  maxWidth: "100%",
  height: "min(70vh, 520px)",
  minHeight: "180px",
  maxHeight: "70vh",
  objectFit: "contain",
  background: "#111",
  pointerEvents: "auto",
};

function isVideoTarget(event: Event) {
  const target = event.target as HTMLElement | null;
  if (!target) return false;
  if (target.tagName === "VIDEO") return true;
  return typeof target.closest === "function" && !!target.closest("video");
}

function stopEditorTakeover(event: Event) {
  event.stopPropagation();
}

function bindPlayableVideo(el: HTMLVideoElement, src: string) {
  el.controls = true;
  el.setAttribute("controls", "");
  el.playsInline = true;
  el.setAttribute("playsinline", "");
  el.setAttribute("webkit-playsinline", "true");
  el.preload = "metadata";
  el.setAttribute("referrerpolicy", "no-referrer");
  if (src && el.getAttribute("src") !== src) el.src = src;
  Object.assign(el.style, VIDEO_BOX);
  const marked = el as HTMLVideoElement & { __xbgPlay?: boolean };
  if (marked.__xbgPlay) return;
  marked.__xbgPlay = true;
  const stop = (event: Event) => {
    if (isVideoTarget(event)) event.stopPropagation();
  };
  el.addEventListener("mousedown", stop);
  el.addEventListener("pointerdown", stop);
  el.addEventListener("click", (event) => {
    event.stopPropagation();
    const wasPaused = el.paused;
    window.setTimeout(() => {
      if (wasPaused && el.paused) el.play().catch(() => undefined);
    }, 40);
  });
}

/**
 * wangEditor's built-in video calls preventDefault on mousedown and renders
 * <source> inside a contenteditable void, so the control never starts
 * playback and width/height "auto" collapses the box to 0. This node puts
 * src + controls on a sized <video> and keeps the pointer event.
 */
function renderPlayableVideo(
  elemNode: VideoElem,
  _children: VNode[] | null,
  editor: IDomEditor
): VNode {
  const { src = "", poster = "", width = "auto", height = "auto" } = elemNode;
  const selected = DomEditor.isNodeSelected(editor, elemNode as never);
  const trimmed = src.trim();

  let inner: VNode;
  if (trimmed.indexOf("<iframe ") === 0) {
    inner = h("div", {
      class: { "w-e-textarea-video-container": true },
      attrs: { "data-selected": selected ? "true" : "" },
      props: { innerHTML: withIframeSize(trimmed, width, height) },
      style: { pointerEvents: "auto", width: "100%" },
    });
  } else if (isBlockedVideoUrl(trimmed)) {
    inner = h(
      "button",
      {
        props: { type: "button" },
        attrs: { type: "button", "data-external-video": trimmed },
        style: {
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          width: "100%",
          height: "44px",
          margin: "8px 0",
          border: "0",
          borderRadius: "8px",
          background: "#131722",
          color: "#ffffff",
          fontSize: "14px",
          cursor: "pointer",
          pointerEvents: "auto",
        },
        on: {
          mousedown: (event: Event) => {
            event.stopPropagation();
          },
          click: (event: Event) => {
            event.preventDefault();
            event.stopPropagation();
            openExternalVideo(trimmed);
          },
        },
      },
      [i18n.global.t("select.openVideo")]
    );
  } else {
    inner = h(
      "div",
      {
        class: { "w-e-textarea-video-container": true },
        attrs: { "data-selected": selected ? "true" : "" },
        style: { pointerEvents: "auto", width: "100%", position: "relative", zIndex: "2" },
      },
      [
        h("video", {
          attrs: {
            controls: "controls",
            src: trimmed,
            contenteditable: "false",
            referrerpolicy: "no-referrer",
            playsinline: "",
            preload: "metadata",
            ...(poster ? { poster } : {}),
          },
          props: {
            controls: true,
            src: trimmed,
            contentEditable: "false",
          },
          class: { "xbg-playable-video": true },
          style: VIDEO_BOX,
          hook: {
            insert(vnode: { elm?: HTMLVideoElement }) {
              if (vnode.elm) bindPlayableVideo(vnode.elm, trimmed);
            },
            update(_old: unknown, vnode: { elm?: HTMLVideoElement }) {
              if (vnode.elm) bindPlayableVideo(vnode.elm, trimmed);
            },
          },
          on: {
            mousedown: stopEditorTakeover,
            pointerdown: stopEditorTakeover,
            click: stopEditorTakeover,
          },
        }),
      ]
    );
  }

  return h(
    "div",
    {
      props: { contentEditable: false },
      attrs: { contenteditable: "false" },
      style: { pointerEvents: "auto", width: "100%" },
      on: {
        mousedown: (event: Event) => {
          if (isVideoTarget(event)) event.stopPropagation();
        },
        pointerdown: (event: Event) => {
          if (isVideoTarget(event)) event.stopPropagation();
        },
        click: (event: Event) => {
          if (isVideoTarget(event)) event.stopPropagation();
        },
      },
    },
    [inner]
  );
}

function videoElemToHtml(elemNode: VideoElem): string {
  const { src = "", poster = "", width = "auto", height = "auto" } = elemNode;
  const trimmed = src.trim();
  if (trimmed.indexOf("<iframe ") === 0) {
    const iframeHtml = withIframeSize(trimmed, width, height);
    return `<div data-w-e-type="video" data-w-e-is-void>\n${iframeHtml}\n</div>`;
  }
  const posterAttr = poster ? ` poster="${escapeAttr(poster)}"` : "";
  return (
    `<div data-w-e-type="video" data-w-e-is-void>\n` +
    `<video controls playsinline${posterAttr}${sizeAttr("width", width)}${sizeAttr(
      "height",
      height
    )} referrerpolicy="no-referrer" src="${escapeAttr(trimmed)}"></video>\n` +
    `</div>`
  );
}

export function registerPlayableVideo() {
  Boot.registerRenderElem({
    type: "video",
    renderElem: renderPlayableVideo as never,
  });
  Boot.registerElemToHtml({
    type: "video",
    elemToHtml: videoElemToHtml as never,
  });
}
