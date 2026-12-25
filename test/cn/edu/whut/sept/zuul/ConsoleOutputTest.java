package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 测试控制台输出实现与控制台重定向的兼容性。
 * @author  程子顺
 * @version 1.0
 */
class ConsoleOutputTest
{
    /**
     * 输出实现构造之后再重定向 System.out，文本仍应写入新的标准输出流。
     */
    @Test
    void printlnUsesCurrentSystemOut()
    {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        ConsoleOutput output = new ConsoleOutput();

        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            output.println("current output");
        }
        finally {
            System.setOut(originalOut);
        }

        assertEquals("current output" + System.lineSeparator(),
                captured.toString(StandardCharsets.UTF_8));
    }
}
