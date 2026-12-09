import request from '/@/utils/request';

export type DatasourceParserPlugins = Record<string, boolean>;

export function fetchList(query?: Object) {
  return request({
    url: '/admin/dsconf/page',
    method: 'get',
    params: query,
  });
}

export function list(query?: Object) {
  return request({
    url: '/admin/dsconf/list',
    method: 'get',
    params: query,
  });
}

export function getParserPlugins() {
  return request({
    url: '/admin/dsconf/parser-plugins',
    method: 'get',
  });
}

export function addObj(obj?: Object) {
  return request({
    url: '/admin/dsconf',
    method: 'post',
    data: obj,
  });
}

export function getObj(id?: string) {
  return request({
    url: '/admin/dsconf/' + id,
    method: 'get',
  });
}

export function delObj(ids?: Object) {
  return request({
    url: '/admin/dsconf',
    method: 'delete',
    data: ids,
  });
}

export function putObj(obj?: Object) {
  return request({
    url: '/admin/dsconf',
    method: 'put',
    data: obj,
  });
}
