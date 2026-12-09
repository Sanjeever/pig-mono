package com.pig4cloud.pig.admin.api.service;

import com.pig4cloud.pig.admin.api.entity.SysDictItem;
import com.pig4cloud.pig.common.core.util.R;

import java.util.List;

public interface DictLookup {

    R<List<SysDictItem>> getDictByType(String type);

}
