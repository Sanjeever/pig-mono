import request from '/@/utils/request';

export function fetchList(query?: Object) {
  return request({
    url: '/admin/template/page',
    method: 'get',
    params: query,
  });
}

export function list() {
  return request({
    url: '/admin/template/list',
    method: 'get',
  });
}

export function online() {
  return request({
    url: '/admin/template/online',
    method: 'get',
  });
}

export function checkVersion() {
  return request({
    url: '/admin/template/checkVersion',
    method: 'get',
  });
}

export function addObj(obj?: Object) {
  return request({
    url: '/admin/template',
    method: 'post',
    data: obj,
  });
}

export function getObj(id?: string) {
  return request({
    url: '/admin/template/' + id,
    method: 'get',
  });
}

export function delObjs(ids?: Object) {
  return request({
    url: '/admin/template',
    method: 'delete',
    data: ids,
  });
}

export function putObj(obj?: Object) {
  return request({
    url: '/admin/template',
    method: 'put',
    data: obj,
  });
}
