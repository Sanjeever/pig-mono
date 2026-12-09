import request from '/@/utils/request';

export function fetchList(query?: Object) {
  return request({
    url: '/admin/group/page',
    method: 'get',
    params: query,
  });
}

export function addObj(obj?: Object) {
  return request({
    url: '/admin/group',
    method: 'post',
    data: obj,
  });
}

export function getObj(id?: string) {
  return request({
    url: '/admin/group/' + id,
    method: 'get',
  });
}

export function delObjs(ids?: Object) {
  return request({
    url: '/admin/group',
    method: 'delete',
    data: ids,
  });
}

export function putObj(obj?: Object) {
  return request({
    url: '/admin/group',
    method: 'put',
    data: obj,
  });
}

export function list() {
  return request({
    url: '/admin/group/list',
    method: 'get',
  });
}
