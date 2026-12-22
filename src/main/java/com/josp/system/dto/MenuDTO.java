package com.josp.system.dto;

import com.josp.system.entity.Menu;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单DTO
 *
 * <p>继承 Menu 复用字段与访问器，消除重复字段声明。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MenuDTO extends Menu {
}
