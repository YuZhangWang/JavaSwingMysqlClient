/*
 * @author: YuZhangWang
 * @date: 2026-12-03 03:31:50
 * @link: https://yuzhang.wang/
 */

package frames;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 *  * 登录页面
 *  
 */
public class LoginFrame extends JFrame implements ActionListener, ItemListener
{

    private static String Udrivername = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private JComboBox DatabaseDriver;  // DB数据库方言下拉列表
    private JComboBox DatabaseUrl;     // DB数据库连接字符串下拉列表
    private JTextField IpTf;           // IP地址
    private JTextField DuankouTf;      // IP地址
    private JTextField Dbnam;          // 数据库名称
    private JTextField DbnamTf;        // 数据库账号
    private JPasswordField PasswordTf; // 数据库密码
    private JButton LoginButton = null, ResetButton = null;
    private String Dbnames = null, Passwordname = null, Urlname = null, Drivername = null, Duankouname = null,
                   Dbusernames = null, Dbipname = null;

    public LoginFrame()
    {
        super();
        Image ImageValue = getToolkit().createImage("image/tols.jpg");
        // 设置窗体的图标
        setIconImage(ImageValue);
        getContentPane().setLayout(null);
        JFrameValidate();
        setTitle("MYSQL数据库");
        JLabel BackgroundLabel = new JLabel();

        BackgroundLabel.setBounds(0, 0, 768, 540);
        BackgroundLabel.setText("<html><img width=776 height=574 src='" + this.getClass().getResource("login1.jpg") +
                                "'></html>");
        //   backgroundLabel.setText("<html><img width=776 height=574 src='"
        //     + System.getProperty("user.dir")+"/image/login1.jpg" + "'></html>");
        BackgroundLabel.setLayout(null);

        final JLabel DatabaseDriverLable = new JLabel();
        DatabaseDriverLable.setText("DB数据库方言：");
        DatabaseDriverLable.setBounds(180, 153, 100, 18);
        BackgroundLabel.add(DatabaseDriverLable);

        final JLabel DatabaseUrlLabel = new JLabel();
        DatabaseUrlLabel.setText("DB连接字符串：");
        DatabaseUrlLabel.setBounds(180, 193, 100, 18);
        BackgroundLabel.add(DatabaseUrlLabel);

        final JLabel DatabaseLabel = new JLabel();
        DatabaseLabel.setText("DB数据库名称：");
        DatabaseLabel.setBounds(180, 233, 100, 18);
        BackgroundLabel.add(DatabaseLabel);

        final JLabel DbnameLabel = new JLabel();
        DbnameLabel.setText("DB数据库账号：");
        DbnameLabel.setBounds(180, 273, 100, 18);
        BackgroundLabel.add(DbnameLabel);

        final JLabel DbpasswordLable = new JLabel();
        DbpasswordLable.setText("DB数据库密码：");
        DbpasswordLable.setBounds(180, 313, 100, 18);
        BackgroundLabel.add(DbpasswordLable);

        // DB数据库方言列表
        String[] DatabaseDriverAdd = {"oracle.jdbc.driver.OracleDriver",
                                      "com.ibm.db2.jdbc.app.DB2Driver",
                                      "(sql 2000)com.microsoft.sqlserver.jdbc.SQLServerDriver",
                                      "(sql 2005or2008)com.microsoft.sqlserver.jdbc.SQLServerDriver",
                                      "com.sybase.jdbc.SybDriver",
                                      "com.informix.jdbc.IfxDriver",
                                      "com.mysql.jdbc.Driver",
                                      "org.postgresql.Driver"};
        DatabaseDriver = new JComboBox(DatabaseDriverAdd);
        DatabaseDriver.setSelectedIndex(0);
        DatabaseDriver.setEditable(false);
        DatabaseDriver.addItemListener(this);
        // 335, 203 坐标位置   280, 22 长宽
        DatabaseDriver.setBounds(270, 153, 300, 22);
        BackgroundLabel.add(DatabaseDriver);

        // DB数据库连接字符串列表
        /*
           * "jdbc:oracle:thin:@localhost:1521:orcl",
                 "jdbc:db2://localhost:5000/sample",
                          "jdbc:microsoft:sqlserver://localhost:1433;DatabaseName=db2",
                          "jdbc:sqlserver://localhost:1433;DatabaseName=db2",
                          "jdbc:sybase:Tds:localhost:5007/myDB",
                          "jdbc:informix-sqli://123.45.67.89:1533/myDB",
                          "jdbc:mysql://localhost:3306/myDB",
                          "jdbc:postgresql://localhost/myDB"
           */
        String[] DatabaseUrlAdd = {"jdbc:oracle:thin:@", "jdbc:db2://",       "jdbc:microsoft:sqlserver://",
                                   "jdbc:sqlserver://",  "jdbc:sybase:Tds:",  "jdbc:informix-sqli://",
                                   "jdbc:mysql://",      "jdbc:postgresql://"};
        DatabaseUrl = new JComboBox(DatabaseUrlAdd);
        DatabaseUrl.setSelectedIndex(0);
        DatabaseUrl.addItemListener(this);
        // 禁止操作
        DatabaseUrl.setEditable(false);
        DatabaseUrl.setEnabled(false);
        DatabaseUrl.setBounds(270, 193, 150, 22);
        BackgroundLabel.add(DatabaseUrl);

        IpTf = new JTextField();
        IpTf.setBounds(422, 193, 80, 22);
        BackgroundLabel.add(IpTf);

        final JLabel NameLabel = new JLabel();
        NameLabel.setText(":");
        // 设置字体 “dialog”代表字体，1代表样式(1是粗体，0是平常的）15是字号
        NameLabel.setFont(new java.awt.Font("Dialog", 1, 15));
        NameLabel.setBounds(505, 193, 100, 22);
        BackgroundLabel.add(NameLabel);

        DuankouTf = new JTextField();
        DuankouTf.setBounds(510, 193, 50, 22);
        BackgroundLabel.add(DuankouTf);

        Dbnam = new JTextField();
        Dbnam.setBounds(270, 233, 300, 22);
        BackgroundLabel.add(Dbnam);

        DbnamTf = new JTextField();
        DbnamTf.setBounds(270, 273, 300, 22);
        BackgroundLabel.add(DbnamTf);

        PasswordTf = new JPasswordField();
        PasswordTf.setBounds(270, 313, 300, 22);
        BackgroundLabel.add(PasswordTf);

        LoginButton = new JButton("登录");
        ResetButton = new JButton("重置");
        BackgroundLabel.add(LoginButton);
        BackgroundLabel.add(ResetButton);
        LoginButton.setBounds(280, 360, 80, 30);
        ResetButton.setBounds(400, 360, 80, 30);
        LoginButton.addActionListener(this);
        ResetButton.addActionListener(this);

        getContentPane().add(BackgroundLabel);
    }

    public void JFrameValidate()
    {
        Toolkit Tk = getToolkit(); // 获得屏幕的宽和高
        Dimension Dim = Tk.getScreenSize();
        this.setResizable(false);
        this.setBounds(Dim.width / 2 - 380, Dim.height / 2 - 270, 776, 574);
        validate();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // 下拉列表改变时的事件处理
    public void itemStateChanged(ItemEvent FifthValue)
    {
        if (FifthValue.getSource() == DatabaseDriver)
        {
            if (FifthValue.getStateChange() == ItemEvent.SELECTED && DatabaseDriver.getSelectedIndex() != -1)
                DatabaseUrl.setSelectedIndex(DatabaseDriver.getSelectedIndex());
        }
        else if (FifthValue.getSource() == DatabaseUrl)
        {
            if (FifthValue.getStateChange() == ItemEvent.SELECTED && DatabaseUrl.getSelectedIndex() != -1)
                DatabaseUrl.setSelectedIndex(DatabaseUrl.getSelectedIndex());
        }

        return;
    }

    // 登录 和重置事件的处理
    public void actionPerformed(ActionEvent FifthValue)
    {
        if (FifthValue.getSource() == LoginButton)
        {                // 登录
            getValues(); // 得到界面中的所有项的值
            CheckUser(); // 登录验证
        }
        else if (FifthValue.getSource() == ResetButton)
        {
            //			reset();// 重新设置各项的值
        }
    }

    private void CheckUser()
    {
        if (Dbipname == null || Dbipname.equals(""))
        {
            JOptionPane.showMessageDialog(this,
                                          "<html><h4>"
                                              + "请输入连接数据库服务器IP地址、IP不容许为空值！"
                                              + "<html><h4>",
                                          "警告", JOptionPane.WARNING_MESSAGE);
        }
        else if (Duankouname == ":" || Duankouname.equals(":"))
        {
            JOptionPane.showMessageDialog(this,
                                          "<html><h4>"
                                              + "请输入数据库端口、端口不容许为空！"
                                              + "<html><h4>",
                                          "警告", JOptionPane.WARNING_MESSAGE);
        }
        else if (Dbnames == ":" || Dbnames.equals(":") || Dbnames == "/" || Dbnames.equals("/") ||
                 Dbnames == ";DatabaseName=" || Dbnames.equals(";DatabaseName="))
        {
            JOptionPane.showMessageDialog(this,
                                          "<html><h4>"
                                              + "请输入数据库名称、数据库名称不容许为空！"
                                              + "<html><h4>",
                                          "警告", JOptionPane.WARNING_MESSAGE);
        }
        else if (Dbusernames == null || Dbusernames.equals(""))
        {
            JOptionPane.showMessageDialog(this,
                                          "<html><h4>"
                                              + "请输入登录账号、账号不能为空！"
                                              + "<html><h4>",
                                          "警告", JOptionPane.WARNING_MESSAGE);
        }
        else
        {

            System.err.println(Drivername);
            System.err.println(getURL());
        }
    }

    // 得到界面中的所有项的值
    private void getValues()
    {
        // 此处由于sql 2000 与 2005 方言一样 但是连接字符串不一样  所有要做区别
        if (DatabaseDriver.getSelectedItem().equals("(sql 2000)com.microsoft.sqlserver.jdbc.SQLServerDriver") ||
            DatabaseDriver.getSelectedItem().equals("(sql 2005or2008)com.microsoft.sqlserver.jdbc.SQLServerDriver"))
        {
            Drivername = Udrivername;
        }
        else
        {
            Drivername = (String)DatabaseDriver.getSelectedItem();
        }
        Urlname = (String)DatabaseUrl.getSelectedItem();
        Dbipname = IpTf.getText().trim();
        // 在端口前面追加：
        StringBuffer SbBuf = new StringBuffer(DuankouTf.getText().trim());
        SbBuf.insert(0, ":");
        Duankouname = SbBuf.toString();
        StringBuffer SbBuffer = new StringBuffer(Dbnam.getText().trim());
        // dbnames = dbnam.getText().trim();
        // 判断数据库追加字符
        if (DatabaseDriver.getSelectedItem().equals("(sql 2000)com.microsoft.sqlserver.jdbc.SQLServerDriver") ||
            DatabaseDriver.getSelectedItem().equals("(sql 2005or2008)com.microsoft.sqlserver.jdbc.SQLServerDriver"))
        {
            SbBuffer.insert(0, ";DatabaseName=");
            Dbnames = SbBuffer.toString();
        }
        else if (DatabaseDriver.getSelectedItem().equals("oracle.jdbc.driver.OracleDriver"))
        {
            SbBuffer.insert(0, ":");
            Dbnames = SbBuffer.toString();
        }
        else if (DatabaseDriver.getSelectedItem().equals("com.ibm.db2.jdbc.app.DB2Driver") ||
                 DatabaseDriver.getSelectedItem().equals("com.sybase.jdbc.SybDriver") ||
                 DatabaseDriver.getSelectedItem().equals("com.informix.jdbc.IfxDriver"))
        {
            SbBuffer.insert(0, "/");
            Dbnames = SbBuffer.toString();
        }
        else if (DatabaseDriver.getSelectedItem().equals("com.mysql.jdbc.Driver"))
        {
            SbBuffer.insert(0, "/");
            Dbnames = SbBuffer.toString();
        }
        else if (DatabaseDriver.getSelectedItem().equals("org.postgresql.Driver"))
        {
            SbBuffer.insert(0, "/");
            Dbnames = SbBuffer.toString();
        }
        Dbusernames = DbnamTf.getText().trim();
        Passwordname = PasswordTf.getText().trim();
    }

    public String getURL()
    {
        StringBuffer Sb = new StringBuffer();
        Sb.append(Urlname);
        Sb.append(Dbipname);
        Sb.append(Duankouname);
        Sb.append(Dbnames);
        return Sb.toString();
    }

    // 重新设置各项的值
    private void Reset()
    {
        DatabaseDriver.setSelectedIndex(0);
        DatabaseUrl.setSelectedIndex(0);
        IpTf.setText("");
        DuankouTf.setText("");
        Dbnam.setText("");
        DbnamTf.setText("");
        PasswordTf.setText("");
    }
}
