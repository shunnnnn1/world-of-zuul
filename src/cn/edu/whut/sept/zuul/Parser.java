package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类是“World-of-Zuul”应用程序的输入解析器。
 * 它把用户在控制台敲入的一行原始文本转换成一条 Command 对象：先读一行，再切词，
 * 然后交给 CommandWords 校验命令词，最后按校验结果构造命令。
 * Game 只和 Command 打交道，不需要知道输入是怎么被拆开的。
 *
 * 本类在构造时绑定标准输入，getCommand() 会在读取输入处阻塞，直到用户敲回车才返回。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser
{
    /**
     * 命令词表，用于判断用户敲入的第一个词是不是一条有效命令。
     */
    private CommandWords commands;

    /**
     * 标准输入的读取器，构造时绑定 System.in。
     * 它自带缓冲区，必须长期复用；如果在每次读输入时重新创建，
     * 已读进缓冲的字符会丢失，用户输入就会出现丢字。
     */
    private Scanner reader;

    /**
     * 创建解析器，准备好命令词表并绑定标准输入。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取一行用户输入并解析成命令。
     * 方法先打印提示符，然后阻塞等待一行输入，再交给 parseLine() 解析。
     *
     * 本方法不会返回 null；用户只输入一个词时，返回的命令第二词为 null。
     * 超过两个词的部分会被截断，第三个词及之后的内容直接丢弃。
     * @return 一条命令对象，用户输入未被识别时其命令词为 null
     */
    public Command getCommand()
    {
        System.out.print("> ");

        String inputLine = reader.nextLine();

        return parseLine(inputLine);
    }

    /**
     * 把一行输入解析成命令。
     * 输入按空白切分成最多两个词，第一个词交给命令词表校验；
     * 校验通过时构造有效命令，不通过时把命令词设为 null，让 Command.isUnknown() 识别。
     *
     * 空输入返回的命令两个词都为 null；用户只输入一个词时第二词为 null；
     * 超过两个词的部分会被截断，第三个词及之后的内容直接丢弃。
     * @param inputLine 用户输入的一行原始文本
     * @return 一条命令对象，用户输入未被识别时其命令词为 null
     */
    public Command parseLine(String inputLine)
    {
        String word1 = null;
        String word2 = null;

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 通过指定输出接口打印当前支持的全部命令词，供 help 命令使用。
     * 具体的输出格式由 CommandWords 负责，本方法只做转发。
     * @param output 游戏文本的输出接口
     */
    public void showCommands(GameOutput output)
    {
        commands.showAll(output);
    }

    /**
     * 往词表里追加一条命令词。
     * Game 在注册命令处理者时通过本方法同步词表，保证词表与分派表不会脱节。
     * @param word 命令词
     */
    public void addCommandWord(String word)
    {
        commands.addCommandWord(word);
    }
}
