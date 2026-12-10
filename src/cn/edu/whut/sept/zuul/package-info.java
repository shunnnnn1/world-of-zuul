/**
 * 本包实现了“World-of-Zuul”文本冒险游戏的完整程序。
 *
 * <p>包内共六个类，按职责可以分成四层：Main 是程序入口，只负责创建 Game 并启动；
 * Game 是控制中枢，构建房间地图、驱动输入循环、分派并执行命令；Parser 与 CommandWords
 * 构成输入适配层，负责读入一行文本、切词并校验命令词；Command 与 Room 是数据持有者，
 * 分别保存一条命令的两个词和一个房间的描述与出口。</p>
 *
 * <p>游戏地图目前由 Game.createRooms() 硬编码构建，房间之间以方向名索引出口，
 * 尚未引入图形界面、存档与物件系统。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  程子顺（Javadoc 标注）
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
