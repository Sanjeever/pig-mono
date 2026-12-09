package com.pig4cloud.pig.admin.service.impl;

import com.pig4cloud.pig.admin.api.entity.SysPost;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SysPostServiceImplTests {

    @Test
    void reordersSelectedSlotsAndPreservesOtherPositions() {
        SysPostServiceStub service = new SysPostServiceStub();
        service.sort(List.of(4L, 2L));
        assertThat(service.updates).extracting(SysPost::getPostId).containsExactly(1L, 4L, 3L, 2L);
        assertThat(service.updates).extracting(SysPost::getPostSort).containsExactly(1, 2, 3, 4);
    }

    @Test
    void rejectsMissingDuplicateNullAndUnavailableIdsWithoutWriting() {
        SysPostServiceStub service = new SysPostServiceStub();
        assertThatThrownBy(() -> service.sort(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sort(List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sort(List.of(1L, 1L))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sort(Arrays.asList(1L, null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sort(List.of(1L, 99L))).isInstanceOf(IllegalArgumentException.class);
        assertThat(service.updates).isNull();
    }

    @Test
    void failsWhenBatchUpdateDoesNotSucceed() {
        SysPostServiceStub service = new SysPostServiceStub();
        service.updateResult = false;
        assertThatThrownBy(() -> service.sort(List.of(2L, 1L))).isInstanceOf(IllegalStateException.class)
            .hasMessage("排序保存失败");
    }

}
