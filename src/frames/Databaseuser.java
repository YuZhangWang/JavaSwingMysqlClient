/*
 * @author: YuZhangWang
 * @date: 2026-12-03 03:31:50
 * @link: https://yuzhang.wang/
 */

package frames;

import javax.swing.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;

import java.awt.event.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Databaseuser extends JFrame implements ActionListener
{
    /**
     *
     */
    private static final long serialVersionUID = -5752385183447486351L;
    private static String Username = "";
    private static String Passwd = "";
    boolean Login = false;
    Connection MyCon;
    Statement ExecStat1;
    private JButton Start, Register, JButtonEditUser, ButtonEditeOk;
    private JTextField UsernameValue, JTextFieldRootUser, JTextDataTable;
    private JPasswordField Password, JpassRootPass;
    private JLabel Ui, Pw, JLabelRootUser, JLabelRootPass;
    private int Fwidth = 600, Fheight = 350;
    private JButton OkButton, CancelButton, JButtonRootOk;
    private JList Items;
    private DefaultListModel ListModel;

    public Databaseuser()
    {
        // 窗口名称为MYSQL Login
        super("MYSQL Login");
        // 设置登录窗口为400宽，200高
        this.setBounds(400, 200, Fwidth, Fheight);
        // 设置窗口可见
        setVisible(true);
        // 设置窗口不可调整大小
        setResizable(false);

        // 创建并且设置列表数据模型
        ListModel = new DefaultListModel();
        // 创建进入数据表按钮
        OkButton = new JButton("进入数据表");
        // 添加动作侦听器
        OkButton.addActionListener(this);
        CancelButton = new JButton("Cancel");
        CancelButton.addActionListener(this);
        Ui = new JLabel("用户名:");
        Pw = new JLabel("密码:");
        JLabelRootUser = new JLabel("管理员用户:");
        JLabelRootPass = new JLabel("管理员密码:");
        // hint = new JLabel("Choose a database!");
        UsernameValue = new JTextField(10);
        UsernameValue.setText("root");
        Password = new JPasswordField(10);
        Password.setText("123456");

        JTextFieldRootUser = new JTextField(10);
        JpassRootPass = new JPasswordField(10);

        Start = new JButton("登陆");
        Start.addActionListener(this);
        Register = new JButton("注册");
        Register.addActionListener(this);
        Register.setVisible(false);
        ButtonEditeOk = new JButton("确定");
        ButtonEditeOk.addActionListener(this);

        JButtonRootOk = new JButton("确定");
        JButtonRootOk.addActionListener(this);
        JButtonRootOk.setVisible(false);

        JButtonEditUser = new JButton("修改用户信息");
        JButtonEditUser.addActionListener(this);

        JTextDataTable = new JTextField("数据表：");
        Items = new JList();
        JPanel PNorth = new JPanel();

        PNorth.add(Ui);
        PNorth.add(UsernameValue);
        PNorth.add(Pw);
        PNorth.add(Password);
        PNorth.add(Start);
        PNorth.add(JButtonEditUser);
        PNorth.add(JLabelRootUser);
        PNorth.add(JTextFieldRootUser);
        PNorth.add(JLabelRootPass);
        PNorth.add(JpassRootPass);
        PNorth.add(ButtonEditeOk);
        PNorth.add(JButtonRootOk);

        JLabelRootUser.setVisible(false);
        JLabelRootPass.setVisible(false);
        JTextFieldRootUser.setVisible(false);
        JpassRootPass.setVisible(false);

        JButtonEditUser.setVisible(false);
        ButtonEditeOk.setVisible(false);
        PNorth.setBackground(Color.GREEN);
        PNorth.add(Register);
        JScrollPane Sp = new JScrollPane(Items);
        //		sp.add(jText_dataTable);

        JPanel PSouth = new JPanel();
        PSouth.add(OkButton);

        Container Con = this.getContentPane();
        Con.add(PNorth, BorderLayout.NORTH);
        Con.add(Sp, BorderLayout.CENTER);
        Con.add(PSouth, BorderLayout.SOUTH);
        // con.validate();
        // validate();
        // setContentPane(p);
        // setContentPane(sp);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override public void actionPerformed(ActionEvent Argument)
    {
        // TODO Auto-generated method stub
        if (Argument.getSource() == Start)
        {
            ResultSet Rs;
            int Index = 1;
            int RowCount;
            String User = UsernameValue.getText();
            String Pw = new String(Password.getPassword());

            try
            {
                Class.forName("com.mysql.jdbc.Driver").newInstance();
                //				myCon = DriverManager.getConnection(
                //						"jdbc:mysql://localhost:3306/", user, pw);
                MyCon = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/?useUnicode=true&characterEncoding=utf8", User, Pw);

                Login = true;
                JOptionPane.showMessageDialog(this, "登陆成功!");
                Ui.setText("用户名：" + UsernameValue.getText());
                this.UsernameValue.setVisible(false);
                //				username.setText("用户名: " + );
                this.Pw.setVisible(false);
                this.Password.setVisible(false);
                Start.setVisible(false);
                Register.setVisible(false);
                JButtonEditUser.setVisible(true);
                Password.setText("");
                Statement ExecStat1 = MyCon.createStatement();

                RowCount = ExecStat1.executeUpdate("show databases;");
                Rs = ExecStat1.executeQuery("show databases;");
                // System.out.println(rowCount);
                String[] ListData = new String[RowCount + 1];
                ListData[0] = "数据表：";
                ListModel.addElement(ListData[0]);
                while (Rs.next())
                {
                    ListData[Index] = Rs.getString("Database");

                    ListModel.addElement(ListData[Index]);

                    Index++;
                }
                Items.setModel(ListModel);
                //				list.setListData(listData);

                Username = User;
                Passwd = Pw;
            }
            catch (InstantiationException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
            catch (IllegalAccessException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
            catch (ClassNotFoundException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
            catch (SQLException FifthValue)
            {
                // TODO Auto-generated catch block
                FifthValue.printStackTrace();
                JOptionPane.showMessageDialog(this, "账号或密码错误，请重试!");
            }
        }

        if (Argument.getSource() == Register)
        {
            Connection MyConResponse;
            String Sql = "CREATE USER '" + UsernameValue.getText() + "'@'localhost' IDENTIFIED BY '" +
                         Password.getPassword().toString() + "';";
            String Grant = "grant all privileges on udw.* to '" + UsernameValue.getText() + "'@'localhost'";
            try
            {
                MyConResponse = DriverManager.getConnection("jdbc:mysql://localhost:3306/", "root", "123456");
                Statement ExecStatEditUser = MyConResponse.createStatement();
                ExecStatEditUser.execute(Sql);
                ExecStatEditUser.execute(Grant);
            }
            catch (SQLException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
        }
        else if (Argument.getSource() == JButtonEditUser)
        {

            JLabelRootUser.setVisible(true);
            JLabelRootPass.setVisible(true);
            JTextFieldRootUser.setVisible(true);
            JpassRootPass.setVisible(true);
            this.JButtonRootOk.setVisible(true);

            this.UsernameValue.setVisible(false);
            this.Ui.setVisible(false);
            //			this.UI.setText("用户名：");
            this.Pw.setVisible(false);
            this.Password.setVisible(false);
            this.JButtonEditUser.setVisible(false);

            //			this.username.setVisible(true);
            //			this.UI.setText("用户名：");
            //			this.pw.setVisible(true);
            //			this.password.setVisible(true);
            //			this.jBtn_editUser.setVisible(false);

            //			password.setText("");
        }
        else if (Argument.getSource() == JButtonRootOk)
        {
            String RootName = JTextFieldRootUser.getText();
            String RootPass = new String(JpassRootPass.getPassword());
            Process Process;
            try
            {
                Process = Runtime.getRuntime().exec("cmd /c mysql -u" + RootName + " -p" + RootPass);
                OutputStream Os = Process.getOutputStream();
                OutputStreamWriter WriterValue = new OutputStreamWriter(Os);
                WriterValue.write("exit");
                WriterValue.flush();
                WriterValue.close();
                int ExitCode = Process.waitFor();
                Os.close();

                if (ExitCode == 0)
                {
                    System.out.println("登陆成功！");
                    JOptionPane.showMessageDialog(this, "验证成功，请修改用户信息!");

                    JLabelRootUser.setVisible(false);
                    JLabelRootPass.setVisible(false);
                    JTextFieldRootUser.setVisible(false);
                    JpassRootPass.setVisible(false);
                    JButtonRootOk.setVisible(false);

                    this.UsernameValue.setVisible(true);
                    this.Ui.setText("用户名：");
                    this.Ui.setVisible(true);
                    this.Pw.setVisible(true);
                    this.Password.setVisible(true);
                    this.JButtonEditUser.setVisible(false);

                    this.ButtonEditeOk.setVisible(true);
                }
                else
                {
                    System.out.println("登陆失败，请检查管理员用户是否输入正确！");
                    JOptionPane.showMessageDialog(this, "验证失败，请重新输入!");
                }
            }
            catch (IOException | InterruptedException FifthValue)
            {
                // TODO Auto-generated catch block
                FifthValue.printStackTrace();
            }

            //			password.setText("");
        }
        else if (Argument.getSource() == ButtonEditeOk)
        {
            String EditSql = "rename user '" + UsernameValue.getText().toString() + "'@'127.0.0.1' to '" +
                             Password.getPassword().toString() + "'@'127.0.0.1'";
            //			String sql = "CREATE USER 'myuser'@'%' IDENTIFIED BY '123456';";
            String RootName = JTextFieldRootUser.getText();
            String RootPass = new String(JpassRootPass.getPassword());
            try
            {

                //				Process process = Runtime.getRuntime().exec(
                //						"cmd /c mysql -uroot" + " -p123456");
                Process Process = Runtime.getRuntime().exec("cmd /c mysql -u" + RootName + " -p" + RootPass);
                OutputStream Os = Process.getOutputStream();
                OutputStreamWriter WriterValue = new OutputStreamWriter(Os);
                WriterValue.write("use mysql;");
                if (!Username.equals(UsernameValue.getText()))
                {
                    WriterValue.write(
                        "rename user '" + Username + "'@'localhost' to '" + UsernameValue.getText() +
                        "'@'localhost';"); // 向图形界面输出第二第三条命令。中间 \r\n  作用是用来换行的，
                }
                if (!Passwd.equals(new String(Password.getPassword())))
                {
                    WriterValue.write("update user set authentication_string='' where user='" +
                                      UsernameValue.getText() + "';");
                    WriterValue.write("alter user '" + UsernameValue.getText() + "'@'localhost' identified by '" +
                                      new String(Password.getPassword()) + "';");
                }

                WriterValue.write("flush privileges;");
                WriterValue.flush();
                WriterValue.close();

                int ExitCode = Process.waitFor();
                Os.close();

                if (ExitCode == 0)
                {
                    System.out.println("修改成功！");
                    JOptionPane.showMessageDialog(this, "修改成功，请重新登陆！");

                    ((DefaultListModel)Items.getModel()).removeAllElements();

                    JLabelRootUser.setVisible(false);
                    JLabelRootPass.setVisible(false);
                    JTextFieldRootUser.setVisible(false);
                    JpassRootPass.setVisible(false);
                    JButtonRootOk.setVisible(false);
                    this.JButtonEditUser.setVisible(false);
                    ButtonEditeOk.setVisible(false);

                    this.UsernameValue.setVisible(true);
                    this.Ui.setText("用户名：");
                    this.Ui.setVisible(true);
                    this.Pw.setVisible(true);
                    this.Password.setVisible(true);

                    Start.setVisible(true);

                    MyCon.close();
                }
                else
                {
                    JOptionPane.showMessageDialog(this, "修改失败！");
                    System.out.println("修改失败，请检查管理员用户是否输入正确！");
                }
                //				Process process1 = Runtime.getRuntime().exec(
                //						"cmd /c rename user '123'@'localhost' to '" + username.getText().toString() +
                //"'@'localhost';");
                System.out.println("cmd process1: " + Process.toString());
                //				Statement execStatEditUser = myCon.createStatement();
                //				execStatEditUser.execute(editSql);
            }
            catch (IOException | InterruptedException | SQLException FifthValue)
            {
                // TODO Auto-generated catch block
                FifthValue.printStackTrace();
            }
        }

        if (Argument.getSource() == OkButton)
        {
            if (Login == false)
            {
                JOptionPane.showMessageDialog(this, "请先登陆!");
            }
            else
            {

                Object Selected = Items.getSelectedValue();
                int SelectIndex = Items.getSelectedIndex();

                if (Selected != null && SelectIndex != 0)
                {
                    System.out.println("selected database: " + Selected);
                    Statement ExecStat1;
                    try
                    {
                        ExecStat1 = MyCon.createStatement();
                        ExecStat1.executeUpdate("use " + Selected + ";");

                        DatabaseOperation Operation = new DatabaseOperation(MyCon, Selected.toString());
                        //						op.setSize(300,200);
                        Operation.setVisible(true);
                    }
                    catch (SQLException FifthValue)
                    {
                        // TODO Auto-generated catch block
                        FifthValue.printStackTrace();
                    }
                }
                else
                {
                    JOptionPane.showMessageDialog(this, "请选择要查看的表!");
                }
            }
        }
        if (Argument.getSource() == CancelButton)
        {
            JOptionPane.showMessageDialog(this, "Welcome next time. Bye!");
            System.exit(0);
        }
    }
}
