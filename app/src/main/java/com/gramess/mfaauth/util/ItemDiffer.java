package com.gramess.mfaauth.util;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;

import java.util.Objects;
import java.util.function.Function;

/**
 * DiffUtil.ItemCallback 的工具类。
 * <p>
 * 用函数式接口生成 ItemCallback，避免每个 Adapter 都手写匿名内部类。
 * <p>
 * 用法示例：
 * <pre>
 * ItemDiffer.of(
 *         item -> item.id,                                      // id：判断是不是同一条
 *         item -> item.timestamp + "|" + item.content + "|" + item.format  // 内容：判断是否刷新
 * )
 * </pre>
 */
public final class ItemDiffer
{
    private ItemDiffer()
    {
        // 工具类，禁止实例化
    }

    /**
     * id提取函数 + 内容提取函数
     * <p>
     * areItemsTheSame  → 用 idFunc 提取 id，Objects.equals 比较（判断是不是同一条）
     * areContentsTheSame → 用 compFunc 提取内容值，Objects.equals 比较（判断内容是否相同）
     *
     * @param idFunc   id 提取函数（判断是不是同一条）
     * @param compFunc 内容提取函数（判断内容是否相同）
     * @param <T>      数据类型
     * @param <R>      id 类型
     * @param <E>      内容比较值的类型
     * @return DiffUtil.ItemCallback 实例
     */
    public static <T, R, E> DiffUtil.ItemCallback<T> of(Function<T, R> idFunc, Function<T, E> compFunc)
    {
        return new DiffUtil.ItemCallback<>() {
            @Override
            public boolean areItemsTheSame(@NonNull T oldItem, @NonNull T newItem)
            {
                // 用 idFunc 分别提取新旧数据的 id，相等即视为同一条
                return Objects.equals(idFunc.apply(oldItem), idFunc.apply(newItem));
            }

            @Override
            public boolean areContentsTheSame(@NonNull T oldItem, @NonNull T newItem)
            {
                // 用 compFunc 分别提取新旧数据的内容值，相等即视为内容相同（不刷新该项）
                return Objects.equals(compFunc.apply(oldItem), compFunc.apply(newItem));
            }
        };
    }
}
