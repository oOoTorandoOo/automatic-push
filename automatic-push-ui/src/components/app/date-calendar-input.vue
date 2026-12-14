<template>
  <view class="date-selector" @click="openCalendar">
    <view class="selector-content">
      <view class="selector-label">
        {{ displayText }}
      </view>
    </view>
    <view class="calendar-icon-wrap">
      <u-icon name="calendar" size="16" :color="iconColor"></u-icon>
    </view>
  </view>

  <u-calendar
    v-model="calendarVisible"
    :show="calendarVisible"
    :default-date="calendarDefaultDate"
    mode="date"
    :min-date="calendarMinDate"
    :max-date="calendarMaxDate"
    :month-num="monthNum"
    :show-confirm="showConfirm"
    :show-title="true"
    :show-subtitle="true"
    :close-on-click-overlay="true"
    :safe-area-inset-bottom="true"
    :z-index="zIndex"
    :round="20"
    color="#f5b21b"
    :title="title"
    :confirm-text="confirmText"
    @confirm="handleDateConfirm"
    @change="handleDateChange"
    @close="calendarVisible = false"
    @update:modelValue="calendarVisible = $event"
  ></u-calendar>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";

interface Props {
  modelValue?: string;
  placeholder?: string;
  minDate?: string;
  maxDate?: string;
  monthNum?: number;
  title?: string;
  confirmText?: string;
  showConfirm?: boolean;
  iconColor?: string;
  zIndex?: number;
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: "",
  placeholder: "选择日期",
  minDate: "",
  maxDate: "",
  monthNum: 13,
  title: "选择日期",
  confirmText: "确认",
  showConfirm: true,
  iconColor: "#f5b21b",
  zIndex: 10075,
});

const emit = defineEmits<{
  (e: "update:modelValue", value: string): void;
  (e: "update:model-value", value: string): void;
  (e: "input", value: string): void;
  (e: "change", value: string): void;
  (e: "confirm", value: string): void;
}>();

const calendarVisible = ref(false);
const selectedValue = ref("");
const pendingDate = ref("");
const calendarMinDate = ref("");
const calendarMaxDate = ref("");
const calendarDefaultDate = ref("");

const formatDate = (date: Date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const getToday = () => formatDate(new Date());

const getOneYearAgo = () => {
  const date = new Date();
  date.setFullYear(date.getFullYear() - 1);
  return formatDate(date);
};

const toTimestamp = (value: string): number => {
  if (!value) return Date.now();
  const parsed = new Date(value.replace(/-/g, "/"));
  const time = parsed.getTime();
  return Number.isNaN(time) ? Date.now() : time;
};

const displayText = computed(
  () => selectedValue.value || props.modelValue || props.placeholder
);

const emitDateValue = (value: string) => {
  selectedValue.value = value;
  emit("update:modelValue", value);
  emit("update:model-value", value);
  emit("input", value);
  emit("change", value);
};

const clampDateValue = (value: string): string => {
  if (!value) return "";

  const ts = toTimestamp(value);
  const minTs = toTimestamp(calendarMinDate.value || getOneYearAgo());
  const maxTs = toTimestamp(calendarMaxDate.value || getToday());

  if (ts < minTs) return calendarMinDate.value || getOneYearAgo();
  if (ts > maxTs) return calendarMaxDate.value || getToday();
  return formatDate(new Date(ts));
};

const normalizeDateValue = (input: unknown): string => {
  if (!input) return "";

  if (typeof input === "string") {
    if (/^\d{4}-\d{2}-\d{2}$/.test(input)) return input;
    const parsed = new Date(input.replace(/-/g, "/"));
    return Number.isNaN(parsed.getTime()) ? "" : formatDate(parsed);
  }

  if (typeof input === "number") {
    const parsed = new Date(input);
    return Number.isNaN(parsed.getTime()) ? "" : formatDate(parsed);
  }

  if (Array.isArray(input)) {
    if (input.length === 3) {
      const year = Number(input[0]);
      const month = Number(input[1]);
      const day = Number(input[2]);

      if (!Number.isNaN(year) && !Number.isNaN(month) && !Number.isNaN(day)) {
        return `${String(year).padStart(4, "0")}-${String(month).padStart(
          2,
          "0"
        )}-${String(day).padStart(2, "0")}`;
      }
    }

    if (input.length === 1 && typeof input[0] === "number") {
      const parsed = new Date(input[0]);
      return Number.isNaN(parsed.getTime()) ? "" : formatDate(parsed);
    }
  }

  if (typeof input === "object") {
    const anyInput = input as Record<string, unknown>;

    const year = Number(anyInput.year);
    const month = Number(anyInput.month);
    const day = Number(anyInput.day);
    if (!Number.isNaN(year) && !Number.isNaN(month) && !Number.isNaN(day)) {
      return `${String(year).padStart(4, "0")}-${String(month).padStart(
        2,
        "0"
      )}-${String(day).padStart(2, "0")}`;
    }

    const nested =
      anyInput.result ?? anyInput.value ?? anyInput.date ?? anyInput.selected;

    if (nested && nested !== input) {
      return normalizeDateValue(nested);
    }
  }

  if (input instanceof Date) {
    return Number.isNaN(input.getTime()) ? "" : formatDate(input);
  }

  return "";
};

const extractDateValue = (event: any): string => {
  const candidates: unknown[] = [
    event?.result,
    event?.value,
    event?.detail?.value,
    event?.date,
    event?.fullDate,
    event?.fulldate,
    event?.selected,
    event,
  ];

  for (const item of candidates) {
    const normalized = normalizeDateValue(item);
    if (normalized) return normalized;
  }

  return "";
};

const handleDateConfirm = (event: any) => {
  const fromEvent = extractDateValue(event);
  const value = clampDateValue(fromEvent || pendingDate.value || "");

  if (!value) {
    calendarVisible.value = false;
    return;
  }

  emitDateValue(value);
  emit("confirm", value);
  calendarVisible.value = false;
  pendingDate.value = "";
};

const handleDateChange = (event: any) => {
  const value = clampDateValue(extractDateValue(event));
  if (!value) return;

  pendingDate.value = value;

  // 与合约列表一致，变化即回填，避免某些端 confirm 事件不带值导致不回填。
  emitDateValue(value);

  if (!props.showConfirm) {
    emit("confirm", value);
    calendarVisible.value = false;
    pendingDate.value = "";
  }
};

const syncCalendarRange = () => {
  calendarMinDate.value = props.minDate || getOneYearAgo();
  calendarMaxDate.value = props.maxDate || getToday();
  calendarDefaultDate.value =
    clampDateValue(props.modelValue || calendarMaxDate.value) ||
    calendarMaxDate.value;
};

const openCalendar = () => {
  syncCalendarRange();
  selectedValue.value = props.modelValue || selectedValue.value;
  pendingDate.value = "";
  calendarVisible.value = true;
};
</script>

<style scoped lang="scss">
.date-selector {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f0f8ff;
  padding: 16rpx 20rpx;
  border-radius: 12rpx;
  border: 1px solid #e9ecef;
  min-height: 60rpx;
  transition: all 0.2s ease-in-out;

  &:active {
    background: #e3f2fd;
    transform: scale(0.98);
  }
}

.selector-content {
  flex: 1;
  min-width: 0;
}

.selector-label {
  font-size: 24rpx;
  font-weight: 600;
  color: #343a40;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.calendar-icon-wrap {
  display: flex;
  align-items: center;
  margin-left: 8rpx;
}
</style>
