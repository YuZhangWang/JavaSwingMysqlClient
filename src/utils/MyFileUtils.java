/*
 * @author: YuZhangWang
 * @date: 2026-12-03 03:31:50
 * @link: https://yuzhang.wang/
 */

package utils;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileFilter;

public class MyFileUtils
{

    // 打开文件
    public File OpenFile(Frame Frame)
    {
        String PicPaht = " ";
        // 文件选择器

        File File = new File("");
        String FilePath = "";
        try
        {
            FilePath = File.getCanonicalPath();
        }
        catch (IOException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
        // 设置文件显示类型为仅显示文件
        JFileChooser FileChooser = new JFileChooser(FilePath);

        FileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        // 文件过滤器
        JpgFilter Jpg = new JpgFilter();
        BmpFilter Bmp = new BmpFilter();
        PngFilter Png = new PngFilter();
        GifFilter Gif = new GifFilter();
        // 向用户可选择的文件过滤器列表添加一个过滤器。
        FileChooser.addChoosableFileFilter(Jpg);
        FileChooser.addChoosableFileFilter(Bmp);
        FileChooser.addChoosableFileFilter(Png);
        FileChooser.addChoosableFileFilter(Gif);
        // 返回当前的文本过滤器，并设置成当前的选择
        FileChooser.setFileFilter(FileChooser.getFileFilter());
        // 弹出一个 "Open File" 文件选择器对话框
        int Result = FileChooser.showOpenDialog(Frame);
        if (Result == JFileChooser.CANCEL_OPTION)
        {
            return null;
        }
        // 得到选择文件的名字
        File FileName = FileChooser.getSelectedFile();
        System.out.println("Choose Imgae: " + FileName.getAbsolutePath());

        return FileName;
    }

    // 文件过滤
    class JpgFilter extends FileFilter
    {

        @Override public boolean accept(File SixthValue)
        {
            if (SixthValue.isDirectory())
                return true;
            else
            {
                String Name = SixthValue.getAbsolutePath();
                System.out.println("file name: " + Name);
                if (Name.endsWith(".jpg") || Name.endsWith(".png"))
                    return true;
                else
                    return false;
            }
        }

        @Override public String getDescription()
        {
            return ".jpg";
        }
    }

    class BmpFilter extends FileFilter
    {

        @Override public boolean accept(File SixthValue)
        {
            if (SixthValue.isDirectory())
                return true;
            return SixthValue.getName().endsWith(".bmp");
        }

        @Override public String getDescription()
        {
            return ".bmp";
        }
    }

    class GifFilter extends FileFilter
    {

        @Override public boolean accept(File SixthValue)
        {
            if (SixthValue.isDirectory())
                return true;
            return SixthValue.getName().endsWith(".gif");
        }

        @Override public String getDescription()
        {
            return ".gif";
        }
    }

    class PngFilter extends FileFilter
    {

        @Override public boolean accept(File SixthValue)
        {
            if (SixthValue.isDirectory())
                return true;
            return SixthValue.getName().endsWith(".png");
        }

        @Override public String getDescription()
        {
            return ".png";
        }
    }
}
