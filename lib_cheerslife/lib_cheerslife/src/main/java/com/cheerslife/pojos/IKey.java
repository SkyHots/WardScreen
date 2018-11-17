package com.cheerslife.pojos;

/**
 * 唯一标识符(ID)接口
 *
 * @author rent
 */
public interface IKey<ID> {
    /**
     * 获取唯一标识符
     *
     * @return
     */
    ID getID();
}

