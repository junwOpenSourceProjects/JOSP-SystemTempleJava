package com.josp.system.dto;

import com.josp.system.entity.Notice;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告DTO
 *
 * <p>继承 Notice 复用字段与访问器，消除重复字段声明。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NoticeDTO extends Notice {
}
