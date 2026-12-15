package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 CommandWords 的命令词校验与登记。
 * @author  程子顺
 * @version 1.0
 */
class CommandWordsTest
{
    /**
     * 初始登记的三条命令都能被认出来。
     */
    @Test
    void initialCommandsAreRecognised()
    {
        CommandWords words = new CommandWords();

        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("quit"));
        assertTrue(words.isCommand("help"));
    }

    /**
     * 未登记的词返回 false。
     */
    @Test
    void unknownWordIsRejected()
    {
        CommandWords words = new CommandWords();

        assertFalse(words.isCommand("dance"));
    }

    /**
     * 传入 null 应当返回 false，而不是抛空指针。
     */
    @Test
    void nullIsRejectedWithoutException()
    {
        CommandWords words = new CommandWords();

        assertFalse(words.isCommand(null));
    }

    /**
     * 追加命令词之后，新词可被识别，重复追加也不影响已有词。
     */
    @Test
    void addedCommandIsRecognised()
    {
        CommandWords words = new CommandWords();
        words.addCommandWord("look");
        words.addCommandWord("look");

        assertTrue(words.isCommand("look"));
        assertTrue(words.isCommand("go"));
    }
}
