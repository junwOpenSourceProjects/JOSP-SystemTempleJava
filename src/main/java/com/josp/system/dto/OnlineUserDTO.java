package com.josp.system.dto;

import com.josp.system.entity.OnlineUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 在线用户DTO
 *
 * <p>继承 OnlineUser 复用字段与访问器，消除重复字段声明。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OnlineUserDTO extends OnlineUser {
}
