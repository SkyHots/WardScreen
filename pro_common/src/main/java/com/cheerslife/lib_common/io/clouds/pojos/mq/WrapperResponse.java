package com.cheerslife.lib_common.io.clouds.pojos.mq;

import java.io.Serializable;

public class WrapperResponse<T>
  implements Serializable
{
  public int CODE;
  public T DATA;
  public String MESSAGE;
}
