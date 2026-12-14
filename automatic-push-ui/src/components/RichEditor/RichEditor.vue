<template>
  <div class="rich-editor-wrapper">
    <!-- 工具栏 -->
    <div class="rich-editor-toolbar">
      <Toolbar
        :key="toolbarMode"
        :editor="editorRef"
        :defaultConfig="toolbarConfig"
        :mode="mode"
      />
    </div>
    <!-- 编辑区域 -->
    <div class="rich-editor-body" :style="{ minHeight }">
      <Editor
        :defaultConfig="editorConfig"
        :mode="mode"
        v-model="valueHtml"
        @onCreated="handleCreated"
        @onChange="handleChange"
        @onFocus="handleFocus"
        @onBlur="handleBlur"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import '@wangeditor/editor/dist/css/style.css';
import {
  ref,
  shallowRef,
  onMounted,
  onBeforeUnmount,
  watch,
  computed,
} from 'vue';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
import type { IEditorConfig, IToolbarConfig } from '@wangeditor/editor';
import { registerPlayableVideo } from './video-element';

registerPlayableVideo();

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  placeholder: {
    type: String,
    default: '请输入正文内容...',
  },
  minHeight: {
    type: String,
    default: '500px',
  },
  mode: {
    type: String as () => 'default' | 'simple',
    default: 'default',
  },
  uploadImage: {
    type: Function,
    default: null,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits([
  'update:modelValue',
  'focus',
  'blur',
  'ready',
  'change',
]);

const editorRef = shallowRef();
const isInternalChange = ref(false);

const valueHtml = computed({
  get() {
    return props.modelValue || '';
  },
  set(val: string) {
    // 由 onChange 处理
  },
});

const imageMenu = {
  key: 'group-image',
  title: '图片',
  iconSvg:
    '<svg viewBox="0 0 1024 1024"><path d="M959.877 128l0.123 0.123v767.775l-0.123 0.122H64.102l-0.122-0.122V128.123l0.122-0.123h895.775zM960 64H64C28.795 64 0 92.795 0 128v768c0 35.205 28.795 64 64 64h896c35.205 0 64-28.795 64-64V128c0-35.205-28.795-64-64-64zM832 288.01c0 53.023-42.988 96.01-96.01 96.01s-96.01-42.987-96.01-96.01S682.967 192 735.99 192 832 234.988 832 288.01zM896 832H128V704l224.01-384 256 320h64l224.01-192z"/></svg>',
  menuKeys: ['uploadImage', 'insertImage'],
};

const moreMenuKeys = [
  'undo',
  'redo',
  'fontSize',
  'fontFamily',
  'lineHeight',
  'through',
  'color',
  'bgColor',
  'clearStyle',
  'todo',
  'justifyLeft',
  'justifyCenter',
  'justifyRight',
  'indent',
  'delIndent',
  'emotion',
  'insertVideo',
  'insertTable',
  'codeBlock',
  'blockquote',
  'divider',
  'fullScreen',
];

const moreMenu = {
  key: 'group-more',
  title: '更多',
  iconSvg:
    '<svg viewBox="0 0 1024 1024"><path d="M224 512a80 80 0 1 0 160 0 80 80 0 1 0-160 0zM432 512a80 80 0 1 0 160 0 80 80 0 1 0-160 0zM640 512a80 80 0 1 0 160 0 80 80 0 1 0-160 0z"/></svg>',
  menuKeys: moreMenuKeys,
};

const toolbarMode = ref<'compact' | 'wide'>('wide');
let toolbarMedia: MediaQueryList | null = null;

function syncToolbarMode() {
  toolbarMode.value = window.matchMedia('(max-width: 768px)').matches
    ? 'compact'
    : 'wide';
}

const toolbarConfig = computed<Partial<IToolbarConfig>>(() => {
  if (toolbarMode.value === 'compact') {
    return {
      toolbarKeys: [
        'bold',
        'italic',
        'underline',
        'headerSelect',
        'bulletedList',
        'numberedList',
        'insertLink',
        imageMenu,
        moreMenu,
      ],
    };
  }
  return {
    toolbarKeys: [
      'undo',
      'redo',
      '|',
      'headerSelect',
      'bold',
      'italic',
      'underline',
      '|',
      'bulletedList',
      'numberedList',
      '|',
      'insertLink',
      imageMenu,
      'insertVideo',
      '|',
      {
        ...moreMenu,
        menuKeys: moreMenuKeys.filter(
          (key) => !['undo', 'redo', 'insertVideo'].includes(key),
        ),
      },
    ],
  };
});

// 编辑器配置
const editorConfig: Partial<IEditorConfig> = {
  placeholder: props.placeholder,
  scroll: true,
  autoFocus: false,
  readOnly: props.disabled,
  MENU_CONF: {
    // 字号配置
    fontSize: {
      fontSizeList: [
        '12px',
        '13px',
        '14px',
        '15px',
        '16px',
        '18px',
        '20px',
        '22px',
        '24px',
        '28px',
        '32px',
        '36px',
        '48px',
      ],
    },
    // 字体配置
    fontFamily: {
      fontFamilyList: [
        { name: '默认字体', value: '' },
        { name: '微软雅黑', value: 'Microsoft YaHei' },
        { name: '宋体', value: 'SimSun' },
        { name: '黑体', value: 'SimHei' },
        { name: '楷体', value: 'KaiTi' },
        { name: 'Arial', value: 'Arial' },
        { name: 'Times New Roman', value: 'Times New Roman' },
      ],
    },
    // 行高配置
    lineHeight: {
      lineHeightList: ['1', '1.15', '1.5', '1.75', '2', '2.5', '3'],
    },
    // 颜色配置
    color: {
      colors: [
        '#000000',
        '#333333',
        '#666666',
        '#999999',
        '#cccccc',
        '#ff0000',
        '#ff4d4f',
        '#ff7a45',
        '#ffa940',
        '#ffc53d',
        '#ffec3d',
        '#bae637',
        '#73d13d',
        '#36cfc9',
        '#40a9ff',
        '#597ef7',
        '#9254de',
        '#f759ab',
        '#ffffff',
        '#fa541c',
        '#faad14',
        '#52c41a',
        '#13c2c2',
        '#1890ff',
        '#722ed1',
        '#eb2f96',
      ],
    },
    bgColor: {
      colors: [
        '#000000',
        '#333333',
        '#666666',
        '#999999',
        '#cccccc',
        '#ff0000',
        '#ff4d4f',
        '#ff7a45',
        '#ffa940',
        '#ffc53d',
        '#ffec3d',
        '#bae637',
        '#73d13d',
        '#36cfc9',
        '#40a9ff',
        '#597ef7',
        '#9254de',
        '#f759ab',
        '#ffffff',
        '#fff1f0',
        '#fff7e6',
        '#fcffe6',
        '#e6fffb',
        '#e6f7ff',
        '#f9f0ff',
        '#fff0f6',
        '#fffbe6',
      ],
    },
    // 图片上传配置
    uploadImage: {
      maxFileSize: 10 * 1024 * 1024, // 10MB
      allowedFileTypes: ['image/*'],
      // 关键选择：uni-app H5 中 wangEditor 默认隐藏 input 点击常失效，改走 uni.chooseImage
      async customBrowseAndUpload(
        insertFn: (url: string, alt?: string, href?: string) => void,
      ) {
        if (!props.uploadImage) {
          console.warn('未配置 uploadImage，无法上传图片');
          return;
        }
        try {
          const res: any = await new Promise((resolve, reject) => {
            uni.chooseImage({
              count: 1,
              sizeType: ['compressed'],
              sourceType: ['album', 'camera'],
              success: resolve,
              fail: reject,
            });
          });
          const filePath = res?.tempFilePaths?.[0];
          if (!filePath) return;

          const url = await props.uploadImage(filePath);
          if (url) {
            insertFn(url, '图片', '');
          }
        } catch (e: any) {
          const msg = e?.errMsg || e?.message || '';
          if (String(msg).includes('cancel')) return;
          console.error('选择/上传图片失败:', e);
          uni.showToast({ title: '图片上传失败', icon: 'none' });
        }
      },
      // 拖拽进编辑器仍走此回调
      async customUpload(
        file: File,
        insertFn: (url: string, alt?: string, href?: string) => void,
      ) {
        if (props.uploadImage) {
          try {
            const url = await props.uploadImage(file);
            if (url) {
              insertFn(url, file.name || '图片', '');
            }
          } catch (e) {
            console.error('图片上传失败:', e);
            uni.showToast({ title: '图片上传失败', icon: 'none' });
          }
        }
      },
    },
    // 插入图片校验
    insertImage: {
      checkImage(src: string) {
        if (!src) return false;
        return true;
      },
    },
    // 视频上传 - 暂不支持自定义上传，仅支持链接插入
    uploadVideo: {
      customUpload(file: File, insertFn: (url: string) => void) {
        console.warn('暂不支持视频上传，请使用视频链接');
      },
    },
  },
};

function handleCreated(editor: any) {
  editorRef.value = editor;
  if (props.disabled) {
    editor.disable();
  }
  emit('ready', editor);
}

function handleChange(editor: any) {
  if (!editor) return;
  isInternalChange.value = true;
  const html = editor.getHtml();
  emit('update:modelValue', html);
  emit('change', html);
  setTimeout(() => {
    isInternalChange.value = false;
  }, 0);
}

function handleFocus(editor: any) {
  emit('focus');
}

function handleBlur(editor: any) {
  emit('blur');
}

// 监听外部值变化
watch(
  () => props.modelValue,
  (newVal) => {
    if (isInternalChange.value) return;
    if (!editorRef.value) return;
    const currentHtml = editorRef.value.getHtml();
    if (newVal !== currentHtml) {
      editorRef.value.setHtml(newVal || '<p><br></p>');
    }
  },
);

// 监听 disabled 变化
watch(
  () => props.disabled,
  (val) => {
    if (!editorRef.value) return;
    val ? editorRef.value.disable() : editorRef.value.enable();
  },
);

onMounted(() => {
  toolbarMedia = window.matchMedia('(max-width: 768px)');
  syncToolbarMode();
  toolbarMedia.addEventListener('change', syncToolbarMode);
});

onBeforeUnmount(() => {
  toolbarMedia?.removeEventListener('change', syncToolbarMode);
  const editor = editorRef.value;
  if (editor) {
    editor.destroy();
  }
});

defineExpose({
  getEditor: () => editorRef.value,
  getHtml: () => editorRef.value?.getHtml() || '',
  getText: () => editorRef.value?.getText() || '',
  setHtml: (html: string) => editorRef.value?.setHtml(html),
  isEmpty: () => editorRef.value?.isEmpty() ?? true,
});
</script>

<style lang="scss">
/* ===== 编辑器外层容器 ===== */
.rich-editor-wrapper {
  border: 1px solid #f0f2f5;
  border-radius: 12px;
  overflow: visible;
  background: #fff;

  &:focus-within {
    border-color: #131722;
  }
}

.rich-editor-toolbar {
  border-bottom: 1px solid #f0f2f5 !important;
  background: #ffffff !important;
  position: sticky;
  top: 0;
  z-index: 100;
}

.rich-editor-wrapper .rich-editor-toolbar .w-e-toolbar {
  background: #ffffff !important;
  border-bottom: none !important;
  flex-wrap: wrap !important;
  padding: 4px 8px !important;
  gap: 2px;
}

.rich-editor-wrapper .w-e-bar-item button {
  padding: 4px 6px !important;
  border-radius: 8px !important;
  color: #131722 !important;
  font-size: 14px !important;
  height: 32px !important;
  min-width: 32px !important;
  background: transparent !important;
}

.rich-editor-wrapper
  .w-e-toolbar
  > .w-e-bar-item
  > button[data-menu-key='headerSelect'] {
  font-size: 0 !important;
  color: transparent !important;
  width: 32px !important;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23131722' d='M6 4h2.2v6.2h7.6V4H18v16h-2.2v-7.2H8.2V20H6V4z'/%3E%3C/svg%3E") !important;
  background-repeat: no-repeat !important;
  background-position: center !important;
  background-size: 16px 16px !important;
}

.rich-editor-wrapper .w-e-bar-item button:hover {
  background-color: #f5f7fa !important;
  color: #131722 !important;
}

.rich-editor-wrapper .w-e-bar-item button.active,
.rich-editor-wrapper .w-e-bar-item button[data-selected='true'] {
  background-color: #131722 !important;
  color: #ffffff !important;
}

.rich-editor-wrapper
  .w-e-toolbar
  > .w-e-bar-item
  > button[data-menu-key='headerSelect'].active,
.rich-editor-wrapper
  .w-e-toolbar
  > .w-e-bar-item
  > button[data-menu-key='headerSelect'][data-selected='true'] {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23ffffff' d='M6 4h2.2v6.2h7.6V4H18v16h-2.2v-7.2H8.2V20H6V4z'/%3E%3C/svg%3E") !important;
}

.rich-editor-wrapper .w-e-bar-item button.active svg,
.rich-editor-wrapper .w-e-bar-item button[data-selected='true'] svg {
  fill: #ffffff !important;
}

.rich-editor-wrapper .w-e-bar-divider {
  margin: 0 4px !important;
  background-color: #f0f2f5 !important;
  width: 1px !important;
  height: 16px !important;
  align-self: center !important;
}

.rich-editor-wrapper .w-e-bar-item-menus-container {
  border: 1px solid #f0f2f5 !important;
  border-radius: 12px !important;
  background: #ffffff !important;
  box-shadow: 0 8px 24px rgba(19, 23, 34, 0.12) !important;
  padding: 6px !important;
}

@media (max-width: 768px) {
  .rich-editor-wrapper .rich-editor-toolbar .w-e-toolbar {
    flex-wrap: nowrap !important;
    overflow: visible !important;
    padding: 4px 6px !important;
  }

  .rich-editor-wrapper .w-e-bar-item button {
    height: 32px !important;
    min-width: 32px !important;
    padding: 4px !important;
  }
}

/* ===== 编辑区域 ===== */
.rich-editor-body {
  overflow-y: auto;
}

.rich-editor-wrapper .w-e-text-container {
  background: #fff !important;
  border: none !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] {
  padding: 24px 32px !important;
  min-height: 500px !important;
  font-size: 16px !important;
  line-height: 1.8 !important;
  color: #333 !important;
  word-break: break-word !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] p {
  margin: 0 0 16px 0 !important;
  line-height: 1.8 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] h1 {
  font-size: 26px !important;
  font-weight: 700 !important;
  margin: 28px 0 16px !important;
  color: #1a1a1a !important;
  line-height: 1.4 !important;
  padding-bottom: 8px !important;
  border-bottom: 2px solid #f5b21b !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] h2 {
  font-size: 22px !important;
  font-weight: 600 !important;
  margin: 24px 0 14px !important;
  color: #1a1a1a !important;
  line-height: 1.4 !important;
  padding-left: 12px !important;
  border-left: 4px solid #f5b21b !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] h3 {
  font-size: 19px !important;
  font-weight: 600 !important;
  margin: 20px 0 12px !important;
  color: #333 !important;
  line-height: 1.4 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] h4 {
  font-size: 17px !important;
  font-weight: 600 !important;
  margin: 16px 0 10px !important;
  color: #333 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] blockquote {
  border-left: 4px solid #f5b21b !important;
  padding: 14px 18px !important;
  background: #fffdf5 !important;
  margin: 18px 0 !important;
  color: #666 !important;
  font-size: 15px !important;
  line-height: 1.8 !important;
  border-radius: 0 6px 6px 0 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] img {
  max-width: 100% !important;
  border-radius: 6px !important;
  margin: 16px auto !important;
  display: block !important;
}

.rich-editor-wrapper :deep(video),
.rich-editor-wrapper :deep(video.xbg-playable-video) {
  pointer-events: auto !important;
  display: block !important;
  box-sizing: border-box !important;
  max-width: 100% !important;
  width: 100% !important;
  height: min(70vh, 520px) !important;
  max-height: 70vh !important;
  min-height: 180px !important;
  object-fit: contain !important;
  background: #111 !important;
  position: relative;
  z-index: 2;
  user-select: auto !important;
  -webkit-user-select: auto !important;
}

.rich-editor-wrapper :deep(.w-e-textarea-video-container) {
  pointer-events: auto !important;
  display: block;
  width: 100%;
  position: relative;
  z-index: 2;
}

.rich-editor-wrapper :deep([data-slate-spacer]) {
  pointer-events: none !important;
  height: 0 !important;
  overflow: hidden !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] table {
  width: 100% !important;
  border-collapse: collapse !important;
  margin: 18px 0 !important;
  font-size: 15px !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] table td,
.rich-editor-wrapper .w-e-text-container [data-slate-editor] table th {
  border: 1px solid #e0e0e0 !important;
  padding: 10px 14px !important;
  line-height: 1.2 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] table th {
  background: #fafafa !important;
  font-weight: 600 !important;
  color: #333 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] pre {
  background: #282c34 !important;
  color: #abb2bf !important;
  padding: 18px 20px !important;
  border-radius: 8px !important;
  overflow-x: auto !important;
  margin: 18px 0 !important;
  font-size: 14px !important;
  line-height: 1.6 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] pre code {
  background: none !important;
  color: inherit !important;
  padding: 0 !important;
  font-size: 14px !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] code {
  background: #f5f5f5 !important;
  padding: 2px 6px !important;
  border-radius: 3px !important;
  font-size: 14px !important;
  color: #c7254e !important;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] hr {
  border: none !important;
  border-top: 1px solid #e8e8e8 !important;
  margin: 28px 0 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] ul,
.rich-editor-wrapper .w-e-text-container [data-slate-editor] ol {
  padding-left: 28px !important;
  margin: 12px 0 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] ul li,
.rich-editor-wrapper .w-e-text-container [data-slate-editor] ol li {
  margin: 6px 0 !important;
  line-height: 1.4 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] a {
  color: #576b95 !important;
  text-decoration: none !important;
  border-bottom: 1px solid #576b95 !important;
}

.rich-editor-wrapper .w-e-text-container [data-slate-editor] a:hover {
  color: #f5b21b !important;
  border-bottom-color: #f5b21b !important;
}

/* 占位符 */
.rich-editor-wrapper .w-e-text-placeholder {
  font-style: normal !important;
  color: #bfbfbf !important;
  font-size: 16px !important;
  top: 24px !important;
  left: 32px !important;
}

/* 图片 hover 工具条 */
.rich-editor-wrapper .w-e-text-container .w-e-hover-bar {
  border-radius: 8px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid #e8e8e8 !important;
  padding: 4px 6px !important;
  background: #fff !important;
}

.rich-editor-wrapper .w-e-text-container .w-e-hover-bar .w-e-bar-item button {
  border-radius: 4px !important;
  padding: 4px 6px !important;
  height: 28px !important;
  min-width: 28px !important;
}

/* ===== 全屏模式 ===== */
.w-e-full-screen-container {
  z-index: 99999 !important;
}

/* ===== 弹出层样式 (body 级渲染，需全局选择器) ===== */
body .w-e-drop-panel {
  z-index: 10001 !important;
  border-radius: 10px !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.14) !important;
  border: 1px solid #e8e8e8 !important;
  overflow: hidden !important;
  padding: 8px !important;
  background: #fff !important;
}

/* 颜色选择面板 */
body .w-e-panel-content-color {
  z-index: 10001 !important;
  border-radius: 10px !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.14) !important;
  border: 1px solid #e8e8e8 !important;
  padding: 12px !important;
  background: #fff !important;
}

body .w-e-panel-content-color .color-block {
  border-radius: 4px !important;
  transition: transform 0.15s !important;
}

body .w-e-panel-content-color .color-block:hover {
  transform: scale(1.2) !important;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2) !important;
}

body .w-e-panel-content-color button {
  border-radius: 6px !important;
  transition: background 0.15s !important;
}

body .w-e-panel-content-color button:hover {
  background: #f5f5f5 !important;
}

/* 插入图片、视频、链接弹框 */
body .w-e-modal {
  z-index: 10001 !important;
  width: min(420px, calc(100vw - 48px)) !important;
  min-width: 0 !important;
  max-width: calc(100vw - 48px) !important;
  border: 1px solid #f0f2f5 !important;
  border-radius: 16px !important;
  box-shadow: 0 12px 40px rgba(19, 23, 34, 0.16) !important;
  padding: 20px 20px 16px !important;
  overflow: hidden !important;
  background: #ffffff !important;
  box-sizing: border-box !important;
}

body .w-e-modal .btn-close {
  top: 12px !important;
  right: 12px !important;
  width: 28px !important;
  height: 28px !important;
  border-radius: 8px !important;
  color: #787b86 !important;
}

body .w-e-modal .btn-close:hover {
  background: #f5f7fa !important;
}

body .w-e-modal .btn-close svg {
  width: 14px !important;
  height: 14px !important;
  fill: #787b86 !important;
}

body .w-e-modal .babel-container {
  margin-bottom: 12px !important;
  padding: 0 !important;
  border: 0 !important;
}

body .w-e-modal .babel-container span,
body .w-e-modal label span {
  display: block !important;
  margin-bottom: 6px !important;
  font-size: 12px !important;
  font-weight: 500 !important;
  line-height: 18px !important;
  color: #787b86 !important;
}

.babel-container input {
  width: 80%;
}

body .w-e-modal input[type='text'],
body .w-e-modal input[type='url'],
body .w-e-modal input[type='number'],
body .w-e-modal textarea {
  width: 100% !important;
  height: 40px !important;
  margin: 0 !important;
  padding: 0 12px !important;
  border: 1px solid #e0e3eb !important;
  border-radius: 12px !important;
  background: #ffffff !important;
  color: #131722 !important;
  font-size: 14px !important;
  line-height: 40px !important;
  outline: none !important;
  box-shadow: none !important;
  box-sizing: border-box !important;
}

body .w-e-modal textarea {
  height: 88px !important;
  padding: 10px 12px !important;
  line-height: 22px !important;
  resize: none !important;
}

body .w-e-modal input[type='text']:focus,
body .w-e-modal input[type='url']:focus,
body .w-e-modal input[type='number']:focus,
body .w-e-modal textarea:focus {
  border-color: #131722 !important;
  background: #ffffff !important;
  box-shadow: none !important;
}

body .w-e-modal .button-container {
  margin-top: 4px !important;
  padding: 0 !important;
  display: flex !important;
  gap: 8px !important;
}

body .w-e-modal .button-container button {
  flex: 1 !important;
  height: 40px !important;
  min-width: 0 !important;
  margin: 0 !important;
  padding: 0 16px !important;
  border: 0 !important;
  border-radius: 12px !important;
  background: #131722 !important;
  color: #ffffff !important;
  font-size: 14px !important;
  font-weight: 500 !important;
  line-height: 40px !important;
  cursor: pointer !important;
  box-shadow: none !important;
  transform: none !important;
}

body .w-e-modal .button-container button:hover {
  background: #131722 !important;
  color: #ffffff !important;
  box-shadow: none !important;
  transform: none !important;
}

body .w-e-drop-panel .w-e-select-list ul li:hover,
body .w-e-drop-panel .w-e-select-list ul li.selected {
  background: #f5f7fa !important;
  color: #131722 !important;
}

/* select 下拉列表 */
body .w-e-drop-panel .w-e-select-list {
  border-radius: 8px !important;
  overflow: hidden !important;
}

body .w-e-drop-panel .w-e-select-list ul {
  padding: 4px 0 !important;
  margin: 0 !important;
}

body .w-e-drop-panel .w-e-select-list ul li {
  padding: 6px 16px !important;
  cursor: pointer !important;
  transition: background 0.15s, color 0.15s !important;
  border-radius: 4px !important;
  margin: 0 4px !important;
}

body .w-e-drop-panel .w-e-select-list ul li:hover,
body .w-e-drop-panel .w-e-select-list ul li.selected {
  background: #f5f7fa !important;
  color: #131722 !important;
}

/* Tooltip */
body .w-e-tooltip {
  border-radius: 8px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid #e8e8e8 !important;
  padding: 4px !important;
  background: #fff !important;
}

body .w-e-tooltip button {
  border-radius: 4px !important;
  padding: 4px 8px !important;
  transition: background 0.15s !important;
}

body .w-e-tooltip button:hover {
  background: #f5f5f5 !important;
}

/* 工具栏内的下拉面板(组内展开) */
.rich-editor-wrapper .w-e-bar-item-group .w-e-bar-item-menus-container {
  border-radius: 8px !important;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid #e8e8e8 !important;
  overflow: hidden !important;
  padding: 4px !important;
  background: #fff !important;
}
</style>
