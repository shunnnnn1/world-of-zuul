package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Command 的两个判定方法与两个读取方法。
 * @author  程子顺
 * @version 1.0
 */
class CommandTest
{
    /**
     * 只给一个词时不应把命令判为 Unknown，也不应有第二词。
     */
    @Test
    void oneWordCommandHasNoSecondWord()
    {
        Command command = new Command("help", null);

        assertFalse(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    /**
     * 第一个词为 null 时，isUnknown 应当返回 true。
     */
    @Test
    void nullCommandWordIsUnknown()
    {
        Command command = new Command(null, "east");

        assertTrue(command.isUnknown());
    }

    /**
     * 两个词都给出时，两个 getter 各自取回对应的词。
     */
    @Test
    void bothWordsAreStored()
    {
        Command command = new Command("go", "east");

        assertTrue(command.hasSecondWord());
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }
}
