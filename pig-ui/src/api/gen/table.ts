import request from '/@/utils/request';

export function fetchList(query?: Object) {
  return request({
    url: '/admin/table/page',
    method: 'get',
    params: query,
  });
}

export function putObj(obj?: Object) {
  return request({
    url: '/admin/table',
    method: 'put',
    data: obj,
  });
}

export const useSyncTableApi = (dsName: string, tableName: string, isBatch?: boolean) => {
  return request({
    url: '/admin/table/sync/' + dsName + '/' + tableName,
    method: 'get',
    params: { isBatch: isBatch },
  });
};

export const useTableApi = (dsName: string, tableName: string) => {
  return request.get('/admin/table/' + dsName + '/' + tableName);
};

export const useListTableApi = (dsName: string) => {
  return request.get('/admin/table/list/' + dsName);
};

export const useListTableColumnApi = (dsName: string, tableName: string) => {
  return request.get('/admin/table/column/' + dsName + '/' + tableName);
};

export const useTableFieldSubmitApi = (dsName: string, tableName: string, fieldList: any) => {
  return request.put('/admin/table/field/' + dsName + '/' + tableName, fieldList);
};

export const useGeneratorCodeApi = (tableIds: any) => {
  return request({
    url: '/admin/generator/code',
    method: 'get',
    params: { tableIds: tableIds },
  });
};

export const checkGeneratorPath = (path: string) => {
  return request({
    url: '/admin/generator/check-path',
    method: 'get',
    params: { path },
  });
};

export const useGeneratorPreviewApi = (tableId: any) => {
  return request({
    url: '/admin/generator/preview',
    method: 'get',
    params: { tableId: tableId },
  });
};

export function fetchDictList() {
  return request({
    url: '/admin/dict/list',
    method: 'get',
  });
}

export function groupList() {
  return request({
    url: '/admin/group/list',
    method: 'get',
  });
}
