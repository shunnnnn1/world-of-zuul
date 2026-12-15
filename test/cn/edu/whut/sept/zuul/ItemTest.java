package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 测试 Item 的字段读取与描述拼接。
 * @author  程子顺
 * @version 1.0
 */
class ItemTest
{
    /**
     * 三个字段原样取回。
     */
    @Test
    void fieldsAreStoredAsGiven()
    {
        Item item = new Item("cookie", "a magic cookie", 100);

        assertEquals("cookie", item.getName());
        assertEquals("a magic cookie", item.getDescription());
        assertEquals(100, item.getWeight());
    }

    /**
     * 长描述按“名字 (描述, 重量g)”的格式拼接。
     */
    @Test
    void longDescriptionIsFormattedFromFields()
    {
        Item item = new Item("key", "a small brass key", 30);

        assertEquals("key (a small brass key, 30g)", item.getLongDescription());
    }
}
