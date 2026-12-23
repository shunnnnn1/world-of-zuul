package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Parser 对单行文本的解析结果。
 * @author  程子顺
 * @version 1.0
 */
class ParserTest
{
    /**
     * 只输入一个已登记命令时应当得到无第二词的合法命令。
     */
    @Test
    void oneWordIsParsed()
    {
        Parser parser = new Parser();

        Command command = parser.parseLine("help");

        assertFalse(command.isUnknown());
        assertEquals("help", command.getCommandWord());
        assertFalse(command.hasSecondWord());
    }

    /**
     * 输入两个词时应当分别保存命令词和第二词。
     */
    @Test
    void twoWordsAreParsed()
    {
        Parser parser = new Parser();

        Command command = parser.parseLine("go east");

        assertFalse(command.isUnknown());
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertTrue(command.hasSecondWord());
    }

    /**
     * 超过两个词时只保留前两个词，第三个词及之后的内容被丢弃。
     */
    @Test
    void extraWordsAreTruncated()
    {
        Parser parser = new Parser();

        Command command = parser.parseLine("go east ignored");

        assertFalse(command.isUnknown());
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    /**
     * 空行和只含空白字符的输入都应当解析为未知命令。
     */
    @Test
    void emptyLineIsUnknown()
    {
        Parser parser = new Parser();

        Command empty = parser.parseLine("");
        Command spaces = parser.parseLine("   ");

        assertTrue(empty.isUnknown());
        assertFalse(empty.hasSecondWord());
        assertTrue(spaces.isUnknown());
        assertFalse(spaces.hasSecondWord());
    }

    /**
     * 第一个词未登记时应当得到未知命令，同时保留已经切出的第二词。
     */
    @Test
    void unknownCommandIsParsedAsUnknown()
    {
        Parser parser = new Parser();

        Command command = parser.parseLine("dance fast");

        assertTrue(command.isUnknown());
        assertEquals("fast", command.getSecondWord());
    }
}
