type ApiPath = `/admin/${string}`;
type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
type Body = Record<string, unknown>;

interface PigResponse<T> {
  code: number;
  msg?: string;
  data: T;
}

interface MiniTokens {
  accessToken: string;
  refreshToken: string;
}

const tokenKey = 'pig.mobile.tokens';
let refreshing: Promise<MiniTokens> | undefined;

export class RequestError extends Error {
  constructor(
    message: string,
    public readonly status: number
  ) {
    super(message);
  }
}

export function isH5(): boolean {
  // #ifdef H5
  return true;
  // #endif
  return false;
}

function apiUrl(path: ApiPath) {
  if (isH5()) return path;
  const origin: string | undefined = import.meta.env.VITE_API_ORIGIN;
  if (!origin || !/^https:\/\/[a-z0-9.-]+(?::\d+)?\/?$/i.test(origin)) {
    throw new RequestError('未配置小程序 HTTPS 接口地址', 0);
  }
  return origin.replace(/\/$/, '') + path;
}

function miniTokens(): MiniTokens | undefined {
  const stored = uni.getStorageSync(tokenKey) as Partial<MiniTokens> | undefined;
  if (typeof stored?.accessToken === 'string' && typeof stored.refreshToken === 'string') {
    return { accessToken: stored.accessToken, refreshToken: stored.refreshToken };
  }
}

async function send<T>(path: ApiPath, method: Method, data?: Body, token?: string): Promise<T> {
  const url = apiUrl(path);
  return new Promise((resolve, reject) => {
    uni.request({
      url,
      method,
      data,
      timeout: 15_000,
      header: isH5() ? { 'X-Pig-H5': '1' } : token ? { Authorization: `Bearer ${token}` } : {},
      success({ statusCode, data: response }) {
        const result = response as Partial<PigResponse<T>> | null;
        if (statusCode >= 200 && statusCode < 300 && result?.code === 0) {
          resolve(result.data as T);
          return;
        }
        reject(new RequestError(result?.msg || '请求失败，请稍后重试', statusCode));
      },
      fail() {
        reject(new RequestError('网络连接失败，请重试', 0));
      },
    });
  });
}

function refreshMini(rejectedAccessToken: string) {
  if (refreshing) return refreshing;
  const stored = miniTokens();
  if (!stored) return Promise.reject(new RequestError('登录已过期，请重新登录', 401));
  if (stored.accessToken !== rejectedAccessToken) return Promise.resolve(stored);

  refreshing = send<MiniTokens>('/admin/mobile-auth/weixin/refresh', 'POST', { refreshToken: stored.refreshToken })
    .then((renewed) => {
      if (miniTokens()?.refreshToken === stored.refreshToken) uni.setStorageSync(tokenKey, renewed);
      return renewed;
    })
    .catch((error: unknown) => {
      if (error instanceof RequestError && error.status === 401 && miniTokens()?.refreshToken === stored.refreshToken) {
        uni.removeStorageSync(tokenKey);
      }
      throw error;
    })
    .finally(() => {
      refreshing = undefined;
    });
  return refreshing;
}

export async function request<T>(path: ApiPath, method: Method = 'GET', data?: Body): Promise<T> {
  if (isH5()) return send(path, method, data);

  const tokens = miniTokens();
  if (!tokens) throw new RequestError('请先登录', 401);
  try {
    return await send<T>(path, method, data, tokens.accessToken);
  } catch (error) {
    if (!(error instanceof RequestError) || error.status !== 424) throw error;
    const renewed = await refreshMini(tokens.accessToken);
    if (method === 'GET') return send(path, method, data, renewed.accessToken);
    throw new RequestError('登录状态已恢复，请重新提交', 424);
  }
}

export async function loginMini(code: string) {
  const tokens = await send<MiniTokens>('/admin/mobile-auth/weixin/login', 'POST', { code });
  uni.setStorageSync(tokenKey, tokens);
}

export async function logout() {
  if (isH5()) {
    await send<boolean>('/admin/mobile-auth/h5/logout', 'POST');
    return;
  }
  const tokens = miniTokens();
  if (tokens) {
    await send<boolean>('/admin/mobile-auth/weixin/logout', 'POST', { refreshToken: tokens.refreshToken });
    uni.removeStorageSync(tokenKey);
  }
}
