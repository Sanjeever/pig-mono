import { request } from './request';

export interface CurrentUser {
  username: string;
  nickname?: string;
  permissions: string[];
}

export function getCurrentUser() {
  return request<CurrentUser>('/admin/user/info');
}
