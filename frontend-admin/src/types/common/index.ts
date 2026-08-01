export type Recordable<T = unknown> = Record<string, T>;

export interface BaseEntity {
  createBy?: string;
  createTime?: string;
  id: string;
  updateBy?: string;
  updateTime?: string;
}

export interface OptionItem<T = string> {
  disabled?: boolean;
  label: string;
  value: T;
}

export interface KeyValue<T = string> {
  key: string;
  value: T;
}
