package com.pig4cloud.pig.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.pig4cloud.pig.admin.api.entity.SysPost;
import java.util.Collection;
import java.util.List;

final class SysPostServiceStub extends SysPostServiceImpl {

    Collection<SysPost> updates;

    boolean updateResult = true;

    @Override
    public List<SysPost> list(Wrapper<SysPost> queryWrapper) {
        return List.of(1L, 2L, 3L, 4L).stream().map(id -> {
            SysPost post = new SysPost();
            post.setPostId(id);
            post.setPostSort(id < 3 ? 0 : 10);
            return post;
        }).toList();
    }

    @Override
    public boolean updateBatchById(Collection<SysPost> entityList) {
        updates = entityList;
        return updateResult;
    }

}
