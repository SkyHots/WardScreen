package com.cheerslife.pojos;

import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;

/**
 * 普通实体对象接口,无唯一标识
 */
public interface IPojo extends Initialization, IDispose, IJsonPojo, IDbPojo {
}