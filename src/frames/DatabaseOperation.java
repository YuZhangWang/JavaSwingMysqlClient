/*
 * @author: YuZhangWang
 * @date: 2026-12-03 03:34:08
 * @link: https://yuzhang.wang/
 */

package frames;

import javax.swing.*;
import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import utils.MyFileUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.awt.event.*;
import java.io.FileWriter;

import java.io.Writer;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Vector;

public class DatabaseOperation extends JFrame implements ActionListener, CellEditorListener
{
    /**
     *
     */
    private static final long serialVersionUID = 628305557944421951L;
    private JLabel Input, SqlText;
    private JTextField Content, JFieldColumnName;
    private JButton Search, Detail, ResetValue, ButtonExportOne, ButtonExportAll, ButtonImportSql;
    private JButton DeleteTuple, AddNew, Modify, Save;
    private JButton AddColumn, DeleteColumn;
    private JButton RenameTableValue;
    private Container Con;
    private JPanel PNorth;
    private JPanel PSouth;
    private JPanel PEast;
    private JScrollPane Sp;
    private JTable Table;
    private JComboBox FourthValue, DataType;
    private String Flag = "";
    private int Fwidth = 2000, Fheight = 1600;
    private Connection ConnectValue;
    private Vector<String> VColumn = new Vector<String>();
    private Vector<Vector> VRow = new Vector<Vector>();
    private MyTableModel Atm;
    private CellEditor Ce;
    private int CurrentSelectedRow = 0;
    private PreparedStatement Prestate;
    private boolean AlreadyAddnew = false, AlreadyClickModify = false;
    private int CurrentRowbeModified = -1;
    private String CurrentDatabase = "";
    private int OldId = -1, NewId = -1;
    private ArrayList<String> ArrayListAllSql = new ArrayList<>();
    private String StringSql = " ";

    public DatabaseOperation(Connection Cont, String SelectedDatabase)
    {
        super("数据库： " + SelectedDatabase + ".db");
        ConnectValue = Cont;
        ResultSet Rs;
        Statement ExecStat1;
        CurrentDatabase = SelectedDatabase;

        JFrame ParentFrame = new JFrame();
        Dimension ScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Insets ScreenInsets = Toolkit.getDefaultToolkit().getScreenInsets(ParentFrame.getGraphicsConfiguration());
        final Rectangle FrameBounds =
            new Rectangle(ScreenInsets.left, ScreenInsets.top, ScreenSize.width, ScreenSize.height);

        // sets the bounds of the main frame
        //		parentFrame.setBounds(frameBounds);

        this.setBounds(FrameBounds);
        //		this.setSize(1500,800);
        Input = new JLabel("请输入：");
        Input.setForeground(Color.red);
        Content = new JTextField(10);
        Search = new JButton("搜索");
        Search.addActionListener(this);

        Input.setVisible(false);
        Content.setVisible(false);
        Search.setVisible(false);

        Detail = new JButton("Show Detail");
        Detail.addActionListener(this);

        DeleteTuple = new JButton("删除一行数据");
        DeleteTuple.addActionListener(this);
        AddNew = new JButton("添加一行数据");
        AddNew.addActionListener(this);

        AddColumn = new JButton("增加列");
        AddColumn.addActionListener(this);
        JFieldColumnName = new JTextField("输入列名...");
        JFieldColumnName.setSize(200, 80);
        DataType = new JComboBox();
        DataType.setBackground(Color.WHITE);
        DataType.setForeground(Color.BLACK);
        DataType.addItem("选择数据类型");
        DataType.addItem("int");
        DataType.addItem("float");
        DataType.addItem("double");
        DataType.addItem("varchar(255)");

        DeleteColumn = new JButton("删除列");
        DeleteColumn.addActionListener(this);

        Save = new JButton("提交保存");
        Save.addActionListener(this);
        Modify = new JButton("Edit");
        Modify.setVisible(false);
        Modify.addActionListener(this);
        RenameTableValue = new JButton("修改表结构");
        RenameTableValue.addActionListener(this);
        ResetValue = new JButton("Restore Defaults");
        ResetValue.addActionListener(this);

        ButtonExportOne = new JButton("导出当前操作sql");
        ButtonExportOne.addActionListener(this);
        ButtonExportAll = new JButton("导出所有sql");
        ButtonExportAll.addActionListener(this);

        ButtonImportSql = new JButton("导入SQL并执行");
        ButtonImportSql.addActionListener(this);

        FlowLayout Ddd = new FlowLayout(FlowLayout.LEFT);
        FourthValue = new JComboBox();
        FourthValue.setBackground(Color.WHITE);
        FourthValue.setForeground(Color.BLACK);
        FourthValue.addItem("选择数据表");
        try
        {
            ExecStat1 = ConnectValue.createStatement();
            Rs = ExecStat1.executeQuery("show tables");
            while (Rs.next())
            {
                FourthValue.addItem(Rs.getString("Tables_in_" + SelectedDatabase));
            }
        }
        catch (SQLException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        FourthValue.addActionListener(this);
        PNorth = new JPanel();
        PNorth.setLayout(Ddd);
        PNorth.add(Input);
        PNorth.add(Content);
        PNorth.add(FourthValue);
        PNorth.add(Search);

        PSouth = new JPanel();
        SqlText = new JLabel(" ");
        PSouth.add(SqlText);
        //		pSouth.add(renameTable);
        //		pSouth.add(reset);

        GridLayout Glo = new GridLayout(12, 1);
        PEast = new JPanel();
        PEast.setLayout(Glo);
        PEast.add(DeleteTuple);
        PEast.add(AddNew);
        PEast.add(DataType);
        PEast.add(JFieldColumnName);
        PEast.add(AddColumn);
        PEast.add(RenameTableValue);

        PEast.add(DeleteColumn);
        PEast.add(Save);

        PEast.add(ButtonExportOne);
        PEast.add(ButtonExportAll);
        PEast.add(ButtonImportSql);

        Atm = new MyTableModel();
        Table = new JTable(Atm);
        Table.setAutoscrolls(true);

        Sp = new JScrollPane(Table);
        Sp.getViewport().setView(Table);
        Con = this.getContentPane();
        Con.add(PNorth, BorderLayout.NORTH);
        Con.add(PSouth, BorderLayout.SOUTH);
        Con.add(PEast, BorderLayout.EAST);
        Con.add(Sp, BorderLayout.CENTER);
        Con.validate();
    }

    private static void WriteInFile(File FileValue, ArrayList<String> Content)
    {
        Writer WriterValue = null;
        StringBuilder OutputString = new StringBuilder();
        try
        {
            for (int Index = 0; Index < Content.size(); Index++)
            {
                OutputString.append(Content.get(Index) + "\r\n");
            }

            WriterValue = new FileWriter(FileValue, true); // true表示追加
            WriterValue.write(OutputString.toString());
        }
        catch (IOException FifthValue)
        {
            FifthValue.printStackTrace();
        }
        finally
        {
            try
            {
                WriterValue.close();
            }
            catch (IOException E2)
            {
                E2.printStackTrace();
            }
        }
    }

    /**
     * 读取数据，存入集合中
     */
    public static ArrayList<String> ReadtFile(File FileValue) throws IOException, ParseException
    {
        InputStreamReader Read = null; // 考虑到编码格式
        ArrayList<String> ArrayListInSql = new ArrayList<>();
        try
        {
            Read = new InputStreamReader(new FileInputStream(FileValue), "utf-8");
        }
        catch (UnsupportedEncodingException FifthValue)
        {
            FifthValue.printStackTrace();
        }
        catch (FileNotFoundException FifthValue)
        {
            FifthValue.printStackTrace();
        }
        BufferedReader BufferedReaderValue = new BufferedReader(Read);
        String LineText = null;
        while ((LineText = BufferedReaderValue.readLine()) != null)
        {
            ArrayListInSql.add(LineText);
            System.out.println(LineText);
        }
        Read.close();

        return ArrayListInSql;
    }

    public void actionPerformed(ActionEvent FifthValue)
    {
        if (FifthValue.getSource() == ResetValue)
        {
            System.out.println("Reset button is clicked!");
            Statement ExecStat = null, ExecStat1 = null;
            ResultSet Rs;
            try
            {
                boolean DatabaseExist = false;
                String Database = "movies_info";
                ExecStat1 = ConnectValue.createStatement();
                Rs = ExecStat1.executeQuery("show databases;");
                // System.out.println(rowCount);
                while (Rs.next())
                {
                    if (Rs.getString("Database").equalsIgnoreCase(Database))
                    {
                        DatabaseExist = true;
                        break;
                    }
                }
                ExecStat = ConnectValue.createStatement();
                String Path = "";

                String Query = "drop database " + Database + ";";
                if (DatabaseExist)
                {
                    ExecStat.executeUpdate(Query);
                }
                String
                    Query0 = "create database " + Database + ";",
                    Query1 = "use " + Database + ";",
                    Query2 = "create table movies(ID int(10) not null AUTO_INCREMENT primary key, Title char(100) "
                             + "not null, year int not null);",
                    Query3 = "create table movies_length(movie_ID int(10) not null, Film_length char(10) not null);",
                    Query4 =
                        "create table People(ID int(10) not null AUTO_INCREMENT primary key ,name char(50) not null);",
                    Query5 = "create table People_in_movies(people_id int(10) not null, movie_id int(10) not "
                             + "null,people_role char(10) not null );",
                    Query6 = "create table Genres(ID int(10) not null AUTO_INCREMENT primary key, Film_Type char(50) "
                             + "not null);",
                    Query7 = "create table Type_of_movies(movie_id int(10) not null, Type_ID int(10) not null);",
                    Query8 = "LOAD DATA LOCAL INFILE "
                             + "'" + Path + "Types.txt' INTO TABLE genres LINES TERMINATED BY '\r\n';",
                    Query9 = "LOAD DATA LOCAL INFILE "
                             + "'" + Path + "movies_info.txt' INTO TABLE movies LINES TERMINATED BY '\r\n';",
                    Query10 = "LOAD DATA LOCAL INFILE "
                              + "'" + Path + "movies_length.txt' INTO TABLE movies_length LINES TERMINATED BY '\r\n';",
                    Query11 = "LOAD DATA LOCAL INFILE "
                              + "'" + Path + "people.txt' INTO TABLE people LINES TERMINATED BY '\r\n';",
                    Query12 = "LOAD DATA LOCAL INFILE "
                              + "'" + Path +
                              "People_in_movie.txt' INTO TABLE People_in_movies LINES TERMINATED BY '\r\n';",
                    Query13 = "LOAD DATA LOCAL INFILE "
                              + "'" + Path + "TypesOfMovie.txt' INTO TABLE Type_of_movies LINES TERMINATED BY '\r\n';";
                ExecStat.executeUpdate(Query0);
                ExecStat.executeQuery(Query1);
                ExecStat.executeUpdate(Query2);
                ExecStat.executeUpdate(Query3);
                ExecStat.executeUpdate(Query4);
                ExecStat.executeUpdate(Query5);
                ExecStat.executeUpdate(Query6);
                ExecStat.executeUpdate(Query7);
                ExecStat.executeQuery(Query8);
                ExecStat.executeQuery(Query9);
                ExecStat.executeQuery(Query10);
                ExecStat.executeQuery(Query11);
                ExecStat.executeQuery(Query12);
                ExecStat.executeQuery(Query13);
                System.out.println("Movie database is reset!");
                JOptionPane.showMessageDialog(this, "Restore completed!");
                FourthValue.setSelectedIndex(0);
                Query1 = "use " + CurrentDatabase + ";";
                ExecStat.executeQuery(Query1);
            }
            catch (SQLException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
        }
        if (FifthValue.getSource() == RenameTableValue)
        {
            System.out.println("editTable Table button is clicked!");
            ResultSet AttributesRs;
            Statement ExecStat1;
            String Query = "";
            if (FourthValue.getSelectedIndex() != 0)
            {
                String Selectedtable = (String)FourthValue.getSelectedItem();
                String[] FieldName = null;
                String[] Types = null;
                String[] Newnames = null;
                try
                {
                    ExecStat1 = ConnectValue.createStatement();
                    Query = "describe " + Selectedtable + ";";
                    AttributesRs = ExecStat1.executeQuery(Query);
                    FieldName = getResultSetByAttri(AttributesRs, "Field");
                    Types = getResultSetByAttri(AttributesRs, "Type");

                    RenameTable Rt = new RenameTable(ConnectValue, Selectedtable, FieldName, Types);
                    Rt.setVisible(true);
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Please select a Table!");
            }
        }
        if (FifthValue.getSource() == Modify)
        {
            System.out.println("edit button is clicked!");
            if (FourthValue.getSelectedIndex() != 0)
            {
                if (Table.getSelectedRow() != -1)
                {
                    OldId = Integer.parseInt(Atm.getValueAt(Table.getSelectedRow(), 0).toString());

                    AlreadyClickModify = true;
                    String SelectedTab = (String)FourthValue.getSelectedItem();
                    int Index = Table.getSelectedRow();
                    int InnerIndex = Table.getSelectedColumn();
                    CurrentRowbeModified = Table.getSelectedRow();
                    Prestate = CreateModifyPreStat(SelectedTab, 1, 1, " ");
                    Table.updateUI();

                    Table.editCellAt(Index, InnerIndex);
                    System.out.println("row " + Index + " to be edited");
                    System.out.println("Column " + InnerIndex + " to be edited");
                    Ce = Table.getCellEditor();
                    Ce.addCellEditorListener(this);
                }
                else
                {
                    JOptionPane.showMessageDialog(this, "Please select a tuple to modify!");
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Please select a Table!");
            }
        }
        if (FifthValue.getSource() == Save)
        {
            System.out.println("save button is clicked!");
            Statement ExecStat1;
            Statement ExecStatadd;
            String QueryAllData = "";
            int DeepIndex = 0;
            ResultSet RsAllData;

            if (FourthValue.getSelectedIndex() != 0)
            {
                String SelectedTab = (String)FourthValue.getSelectedItem();

                QueryAllData = "select * from " + SelectedTab + ";";

                try
                {
                    ExecStat1 = ConnectValue.createStatement();
                    RsAllData = ExecStat1.executeQuery(QueryAllData);

                    //					oldID=Integer.parseInt(atm.getValueAt(table.getSelectedRow(), 0).toString());

                    AlreadyClickModify = true;

                    int Index = Table.getSelectedRow();
                    int InnerIndex = Table.getSelectedColumn();
                    CurrentRowbeModified = Table.getSelectedRow();
                    while (RsAllData.next())
                    {
                        Prestate = CreateModifyPreStat(SelectedTab, DeepIndex, 1, RsAllData.getString(1));
                        Prestate.executeUpdate();
                        DeepIndex++;
                    }

                    Table.updateUI();

                    Table.editCellAt(Index, InnerIndex);
                    System.out.println("row " + Index + " to be edited");
                    //					System.out.println("Column " + j+" to be edited" );
                    //					ce = table.getCellEditor();
                    //					ce.addCellEditorListener(this);
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Please select a Table!");
            }

            if (AlreadyAddnew)
            {

                String CurrentTable = (String)FourthValue.getSelectedItem();
                ResultSet AttributesRs;

                String Query = "";
                String[] Types = null;
                String TempQ1 = "";
                String Hint = "";
                int CRow = Table.getSelectedRow();
                try
                {

                    ExecStatadd = ConnectValue.createStatement();
                    Query = "describe " + CurrentTable + ";";
                    AttributesRs = ExecStatadd.executeQuery(Query);
                    Types = getResultSetByAttri(AttributesRs, "Type");

                    if (Table.getRowCount() > DeepIndex)
                    {
                        System.out.println("k = " + DeepIndex);
                        for (int InnerIndex = DeepIndex; InnerIndex < Table.getRowCount(); InnerIndex++)
                        {
                            Prestate = this.CreateAddPreStat(CurrentTable);
                            for (int ThirdValue = 0; ThirdValue < Types.length; ThirdValue++)
                            {
                                System.out.println("Add data new: " + Types[ThirdValue] + "selcet row: " + InnerIndex);
                                if (Types[ThirdValue].startsWith("int"))
                                {
                                    System.out.println("Add data new: int: " + ThirdValue);
                                    Prestate.setInt(ThirdValue + 1,
                                                    Integer.parseInt((String)Atm.getValueAt(InnerIndex, ThirdValue)));
                                }
                                if (Types[ThirdValue].startsWith("varchar"))
                                {
                                    System.out.println("Add data new: char: " + ThirdValue);
                                    Prestate.setString(ThirdValue + 1, (String)Atm.getValueAt(InnerIndex, ThirdValue));
                                    //									prestate.setString(c + 1, "测试");
                                }
                            }

                            Prestate.executeUpdate();
                            //							break;
                        }
                    }

                    for (int SeventhValue = 0; SeventhValue < Types.length; SeventhValue++)
                    {
                        TempQ1 = TempQ1 + (String)Atm.getValueAt(CRow, SeventhValue);

                        if (SeventhValue != (Types.length - 1))
                        {
                            TempQ1 = TempQ1 + ",";
                        }
                    }
                    if (AlreadyAddnew == true)
                    {
                        Hint = "Value(" + TempQ1 + ") has been added to the TABLE " + CurrentTable + "!";
                        AlreadyAddnew = false;
                        CurrentRowbeModified = -1;
                    }
                    else if (AlreadyClickModify == true)
                    {
                        Hint = "Value(" + TempQ1 + ") in TABLE " + CurrentTable + " has been modified!";
                        AlreadyClickModify = false;
                        CurrentRowbeModified = -1;
                    }
                    System.out.println(Hint);
                    JOptionPane.showMessageDialog(this, Hint);
                    System.out.println("oldID:" + OldId);
                    System.out.println("newID:" + NewId);
                    if (CurrentTable.equalsIgnoreCase("movies"))
                    {
                        ExecStat1 = ConnectValue.createStatement();
                        Query = "update movies_length set movie_id=" + NewId + " where movie_id=" + OldId + ";";
                        ExecStat1.executeUpdate(Query);
                        Query = "update people_in_movies set movie_id=" + NewId + " where movie_id=" + OldId + ";";
                        ExecStat1.executeUpdate(Query);
                        Query = "update type_of_movies set movie_id=" + NewId + " where movie_id=" + OldId + ";";
                        ExecStat1.executeUpdate(Query);
                    }

                    if (CurrentTable.equalsIgnoreCase("genres"))
                    {
                        ExecStat1 = ConnectValue.createStatement();
                        Query = "update type_of_movies set type_id=" + NewId + " where type_id=" + OldId + ";";
                        ExecStat1.executeUpdate(Query);
                    }

                    if (CurrentTable.equalsIgnoreCase("people"))
                    {
                        ExecStat1 = ConnectValue.createStatement();
                        Query = "update people_in_movies set people_id=" + NewId + " where people_id=" + OldId + ";";
                        ExecStat1.executeUpdate(Query);
                    }
                    OldId = -1;
                    NewId = -1;
                }
                catch (com.mysql.jdbc.exceptions.jdbc4.MySQLIntegrityConstraintViolationException E0)
                {
                    JOptionPane.showMessageDialog(this, "Duplicate entry for key!");
                    E0.printStackTrace();
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
                catch (NumberFormatException E2)
                {
                    E2.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Please pay attention to Number Format!");
                }
            }
        }
        if (FifthValue.getSource() == DeleteTuple)
        {
            System.out.println("delete button is clicked!");
            int RowselectedIndex = Table.getSelectedRow();

            if (RowselectedIndex != -1)
            {

                try
                {
                    String SelectedTable = (String)FourthValue.getSelectedItem();
                    Prestate = CreateDeletePreStat(SelectedTable, RowselectedIndex);
                    Prestate.executeUpdate();

                    Atm.removeRow(RowselectedIndex);
                    Table.updateUI();
                    JOptionPane.showMessageDialog(this, "Delete successfully!");
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Which one do you want to delete?");
            }
        }
        if (FifthValue.getSource() == AddNew)
        {
            System.out.println("Addnew button is clicked!");
            if (FourthValue.getSelectedIndex() != 0)
            {
                AlreadyAddnew = true;
                String SelectedTab = (String)FourthValue.getSelectedItem();

                Prestate = this.CreateAddPreStat(SelectedTab);

                int ColumnNumber = Table.getColumnCount();
                Vector VTemporary = new Vector();
                for (int Height = 0; Height < ColumnNumber; Height++)
                {
                    VTemporary.add("");
                }
                VRow.add(VTemporary);
                Table.updateUI();
                //				table.changeSelection(table.getRowCount() - 1, 0, false, false);
                CurrentRowbeModified = Table.getSelectedRow();
                int Index = Table.getSelectedRow();
                int InnerIndex = Table.getSelectedColumn();
                //				table.editCellAt(i, j);
                System.out.println("row to be edited:" + Index);
                System.out.println("Column to be edited:" + InnerIndex);
                Ce = Table.getCellEditor();
                //				ce.addCellEditorListener(this);
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Please select a Table!");
            }
        }
        else if (FifthValue.getSource() == AddColumn)
        {
            System.out.println("AddColumn button is clicked!");
            if (FourthValue.getSelectedIndex() != 0)
            {
                AlreadyAddnew = true;
                String SelectedTab = (String)FourthValue.getSelectedItem();

                Prestate = this.CreateAddColumnStat(SelectedTab);

                DefaultTableModel TableModel = (DefaultTableModel)Table.getModel();
                TableModel.addColumn(JFieldColumnName.getText().toString());

                Table.updateUI();
                //				table.changeSelection(table.getRowCount() - 1, 0, false, false);
                CurrentRowbeModified = Table.getSelectedRow();
                int Index = Table.getSelectedRow();
                int InnerIndex = Table.getSelectedColumn();
                //				table.editCellAt(i, j);
                System.out.println("row to be edited:" + Index);
                System.out.println("Column to be edited:" + InnerIndex);
                Ce = Table.getCellEditor();
                //				ce.addCellEditorListener(this);
                try
                {
                    Prestate.execute();
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Please select a Table!");
            }
        }
        else if (FifthValue.getSource() == DeleteColumn)
        {
            System.out.println("deleteColumn button is clicked!");
            Statement ExecStat1;
            String SelectColumnName;
            String Selectedtable = FourthValue.getSelectedItem().toString();
            ResultSet AttributesRs;
            String[] FieldName;

            int SelectColumnIndex = Table.getColumnCount();

            if (Table.getSelectedColumn() < 0)
            {
                SelectColumnIndex = Table.getColumnCount() - 1;
            }
            else
            {
                SelectColumnIndex = Table.getSelectedColumn();

                System.out.println("deleteColumn selectColumnIndex: " + SelectColumnIndex +
                                   "name: " + Table.getColumnName(SelectColumnIndex));
            }

            SelectColumnName = Table.getColumnName(SelectColumnIndex);

            if (FourthValue.getSelectedIndex() == 0)
            {
                JOptionPane.showMessageDialog(this, "请选择一张表！");
            }
            else
            {
                if (Table.getColumnCount() > 0)
                {
                    TableColumnModel ColumnModel = Table.getColumnModel();
                    ColumnModel.removeColumn(ColumnModel.getColumn(SelectColumnIndex));
                    Table.updateUI();
                }
                Prestate = this.CreateDeleteColumnStat(Selectedtable, SelectColumnName);

                try
                {
                    Prestate.execute();
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
            }
        }
        else if (FifthValue.getSource() == ButtonExportOne)
        {
            ArrayList<String> TempSql = new ArrayList<>();
            TempSql.add(StringSql);
            File FileValue = new File("C:\\Users\\Administrator\\Desktop\\sqlout.txt");
            if (!FileValue.exists())
            {
                try
                {
                    FileValue.createNewFile(); // 如果文件不存在则创建文件
                }
                catch (IOException E1)
                {
                    E1.printStackTrace();
                }
            }
            WriteInFile(FileValue, TempSql); // 写入文件
            JOptionPane.showMessageDialog(this, "导出完成!");
        }
        else if (FifthValue.getSource() == ButtonExportAll)
        {
            File FileValue = new File("C:\\Users\\Administrator\\Desktop\\sqlout.txt");
            if (!FileValue.exists())
            {
                try
                {
                    FileValue.createNewFile(); // 如果文件不存在则创建文件
                }
                catch (IOException E1)
                {
                    E1.printStackTrace();
                }
            }
            WriteInFile(FileValue, ArrayListAllSql); // 写入文件
            JOptionPane.showMessageDialog(this, "导出完成!");
        }
        else if (FifthValue.getSource() == ButtonImportSql)
        {
            //			 File file = new File("C:\\Users\\Administrator\\Desktop\\sqlin.txt");
            MyFileUtils FileUtils = new MyFileUtils();

            File FileValue = FileUtils.OpenFile(this);

            Statement ExcuteInSql = null;
            String InSql = "";
            ArrayList<String> ArrayListInSql = new ArrayList<>();
            if (!FileValue.exists())
            {
                System.out.println("文件不存在!");
                JOptionPane.showMessageDialog(this, "文件不存在!");
                return;
            }
            try
            {
                ExcuteInSql = ConnectValue.createStatement();
                ArrayListInSql = ReadtFile(FileValue);
                for (int Index = 0; Index < ArrayListInSql.size(); Index++)
                {
                    InSql += ArrayListInSql.get(Index) + "\n";
                    ExcuteInSql.execute(ArrayListInSql.get(Index));
                    Table.updateUI();
                }
                JOptionPane.showMessageDialog(this, "导入执行完毕！" + InSql);
            }
            catch (IOException E1)
            {
                E1.printStackTrace();
            }
            catch (ParseException E2)
            {
                E2.printStackTrace();
            }
            catch (SQLException E1)
            {
                // TODO Auto-generated catch block
                JOptionPane.showMessageDialog(this, "SQL语句错误!");
                E1.printStackTrace();
            }
        }
        else if (FifthValue.getSource() == Detail)
        {
            System.out.println("show detail button is clicked!");
            Statement ExecStat1;
            String Query;
            String Selectedtable = FourthValue.getSelectedItem().toString();
            ResultSet AttributesRs;
            String[] FieldName;
            if (Table.getSelectedRow() == -1)
            {
                JOptionPane.showMessageDialog(this, "Please select a tuple first!");
            }
            else
            {
                System.out.println("the row selected: " + Table.getSelectedRow());

                try
                {
                    ExecStat1 = ConnectValue.createStatement();
                    Query = "describe " + Selectedtable + ";";
                    AttributesRs = ExecStat1.executeQuery(Query);
                    FieldName = getResultSetByAttri(AttributesRs, "Field");
                    int SelectedRow = Table.getSelectedRow();

                    int SelectedId =
                        Integer.parseInt(((Vector)Atm.getDataVector().elementAt(SelectedRow)).elementAt(0).toString());
                    Vector SelectedColumn = (Vector)Atm.getDataVector().elementAt(SelectedRow);
                    DetailShow Nt = new DetailShow(SelectedId, FourthValue.getSelectedItem().toString(), ConnectValue,
                                                   SelectedColumn, SelectedRow);
                    Nt.setVisible(true);
                }
                catch (SQLException E1)
                {
                    // TODO Auto-generated catch block
                    E1.printStackTrace();
                }
            }
        }
        if ((FifthValue.getSource() == FourthValue) || (FifthValue.getSource() == Search))
        {
            if (FourthValue.getSelectedIndex() != 0)
            {
                boolean NeedRefresh = false;
                String Selcted = "";
                if (!Flag.equals(FourthValue.getSelectedItem()))
                {
                    Selcted = (String)FourthValue.getSelectedItem();
                    NeedRefresh = true;
                    Flag = Selcted;
                }
                Selcted = Flag;
                SearchItem(Selcted, Content.getText(), NeedRefresh, FifthValue.getSource());
            }
            else if (FifthValue.getSource() == Search)
            {
                System.out.println(FourthValue.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Please select a Table!");
            }
            else if (FourthValue.getSelectedIndex() == 0)
            {
                Flag = (String)FourthValue.getSelectedItem();
                Table.clearSelection();
                Table = new JTable();
                Con.remove(Sp);
                Sp = new JScrollPane(Table);
                Con.add(Sp, BorderLayout.CENTER);
                validate();
            }
        }
    }

    private PreparedStatement CreateModifyPreStat(String CurrentTable, int Index, int Id, String OldEditWhere)
    {

        PreparedStatement AddStat = null;

        String Query = "";
        String Prequery1 = "";
        String Prequery2 = "";
        String Prequery = "";
        String TempQ1 = "";
        String TempQ2 = "";
        String[] Types = null;
        ResultSet AttributesRs;

        Statement ExecStat1;
        try
        {
            ExecStat1 = ConnectValue.createStatement();
            Query = "describe " + CurrentTable + ";";

            AttributesRs = ExecStat1.executeQuery(Query);
            String[] Field = getResultSetByAttri(AttributesRs, "Field");
            Types = getResultSetByAttri(AttributesRs, "Type");
            Prequery1 = "UPDATE " + CurrentTable + " SET ";
            if (Types[0].startsWith("int"))
            {
                if (OldEditWhere == null)
                {
                    OldEditWhere = "0";
                }
                TempQ1 = TempQ1 + Field[0] + "=" + Integer.valueOf(OldEditWhere);
            }
            if (Types[0].startsWith("varchar"))
            {
                if (OldEditWhere == null)
                {
                    OldEditWhere = " ";
                }
                TempQ1 = TempQ1 + Field[0] + "= '" + OldEditWhere + "'";
            }

            for (int SeventhValue = 0; SeventhValue < Field.length; SeventhValue++)
            {
                int IntData = 0;
                if (Types[SeventhValue].startsWith("int"))
                {
                    if (Atm.getValueAt(Index, SeventhValue) != null)
                    {
                        IntData = Integer.valueOf(Atm.getValueAt(Index, SeventhValue).toString());
                    }
                    TempQ2 = TempQ2 + Field[SeventhValue] + "= " + IntData;
                }
                if (Types[SeventhValue].startsWith("varchar"))
                {
                    String StringData = " ";
                    if (OldEditWhere != null)
                    {
                        StringData = Atm.getValueAt(Index, SeventhValue).toString();
                    }
                    TempQ2 = TempQ2 + Field[SeventhValue] + "= '" + StringData + "'";
                }

                if (SeventhValue != (Field.length - 1))
                {
                    //						tempQ1 = tempQ1 + ",";
                    TempQ2 = TempQ2 + " , ";
                }
            }
            Prequery2 = " WHERE ";
            Prequery = Prequery1 + TempQ2 + Prequery2 + TempQ1 + ";";
            System.out.println(Prequery);
            StringSql = Prequery;
            ArrayListAllSql.add(Prequery);
            AddStat = ConnectValue.prepareStatement(Prequery);
        }
        catch (SQLException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
        return AddStat;
    }

    private PreparedStatement CreateAddPreStat(String CurrentTable)
    {
        PreparedStatement AddStat = null;
        String Query = "";
        String Prequery1 = "";
        String Prequery2 = "";
        String Prequery = "";
        String TempQ1 = "";
        String TempQ2 = "";
        ResultSet AttributesRs;
        Statement ExecStat1;
        try
        {
            ExecStat1 = ConnectValue.createStatement();
            Query = "describe " + CurrentTable + ";";
            AttributesRs = ExecStat1.executeQuery(Query);
            String[] Field = getResultSetByAttri(AttributesRs, "Field");
            Prequery1 = "INSERT INTO " + CurrentTable + " (";
            for (int SeventhValue = 0; SeventhValue < Field.length; SeventhValue++)
            {
                TempQ1 = TempQ1 + Field[SeventhValue];
                TempQ2 = TempQ2 + "?";
                if (SeventhValue != (Field.length - 1))
                {
                    TempQ1 = TempQ1 + ",";
                    TempQ2 = TempQ2 + ",";
                }
            }
            Prequery2 = ") VALUES(";
            Prequery = Prequery1 + TempQ1 + Prequery2 + TempQ2 + ")";
            System.out.println(Prequery);
            SqlText.setText("sql语句：" + Prequery);
            StringSql = Prequery;
            ArrayListAllSql.add(Prequery);
            AddStat = ConnectValue.prepareStatement(Prequery);
        }
        catch (SQLException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
        return AddStat;
    }

    private PreparedStatement CreateAddColumnStat(String CurrentTable)
    {
        PreparedStatement AddStat = null;

        String Query = "";
        String Prequery1 = "";
        String Prequery2 = "";
        String Prequery = "";
        String TempQ1 = "";
        String TempQ2 = "";
        ResultSet AttributesRs;
        Statement ExecStat1;
        try
        {

            Prequery = "ALTER TABLE " + CurrentTable + " ADD " + JFieldColumnName.getText().toString() + " " +
                       (String)DataType.getSelectedItem() + ";";
            System.out.println(Prequery);

            AddStat = ConnectValue.prepareStatement(Prequery);
            SqlText.setText("sql语句：" + Prequery);
            StringSql = Prequery;
            ArrayListAllSql.add(Prequery);
        }
        catch (SQLException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
        return AddStat;
    }

    private PreparedStatement CreateDeleteColumnStat(String CurrentTable, String SelectColumn)
    {
        PreparedStatement AddStat = null;

        String Prequery2 = "";
        String Prequery = "";

        try
        {

            Prequery = "alter table " + CurrentTable + " drop column " + SelectColumn + ";";
            System.out.println(Prequery);
            AddStat = ConnectValue.prepareStatement(Prequery);
            SqlText.setText("sql语句：" + Prequery);
            StringSql = Prequery;
            ArrayListAllSql.add(Prequery);
        }
        catch (SQLException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
        return AddStat;
    }

    private PreparedStatement CreateDeletePreStat(String CurrentTable, int RowTobedel)
    {

        PreparedStatement AddStat = null;
        String Query = "";
        String Prequery1 = "";
        String Prequery = "";
        int CurrentMid = 0, CurrentPid = 0;
        String Querys = "";
        String TempQ2 = "";
        ResultSet AttributesRs;
        Statement ExecStat1;
        try
        {
            ExecStat1 = ConnectValue.createStatement();
            Query = "describe " + CurrentTable + ";";
            AttributesRs = ExecStat1.executeQuery(Query);
            String[] Field = getResultSetByAttri(AttributesRs, "Field");
            Prequery1 = "DELETE FROM " + CurrentTable + " where ";
            for (int SeventhValue = 0; SeventhValue < Field.length; SeventhValue++)
            {

                TempQ2 = TempQ2 + Field[SeventhValue] + "= '" + Atm.getValueAt(RowTobedel, SeventhValue) + "'";
                if (SeventhValue != (Field.length - 1))
                {
                    TempQ2 = TempQ2 + " and ";
                }
            }
            Prequery = Prequery1 + TempQ2 + ";";
            System.out.println(Prequery);
            AddStat = ConnectValue.prepareStatement(Prequery);
            SqlText.setText("sql语句：" + Prequery);
            StringSql = Prequery;
            ArrayListAllSql.add(Prequery);
            if (CurrentTable.equalsIgnoreCase("movies"))
            {
                CurrentMid = Integer.parseInt(Atm.getValueAt(RowTobedel, 0).toString());
                Querys = "delete from people_in_movies where people_in_movies.movie_id=" + CurrentMid + ";";
                ExecStat1 = ConnectValue.createStatement();
                ExecStat1.executeUpdate(Querys);
                Querys = "delete from movies_length where movies_length.movie_id=" + CurrentMid + ";";
                ExecStat1.executeUpdate(Querys);
                Querys = "delete from type_of_movies where type_of_movies.movie_id=" + CurrentMid + ";";
                ExecStat1.executeUpdate(Querys);
            }
            if (CurrentTable.equalsIgnoreCase("people"))
            {
                CurrentPid = Integer.parseInt(Atm.getValueAt(RowTobedel, 0).toString());
                Querys = "delete from people_in_movies where people_in_movies.people_id=" + CurrentPid + ";";
                ExecStat1 = ConnectValue.createStatement();
                ExecStat1.executeUpdate(Querys);
            }
        }
        catch (SQLException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
        return AddStat;
    }

    private void SearchItem(String Selectedtable, String Input, boolean Needrefresh, Object O)
    {
        ResultSet Rs, AttributesRs;
        int Index = 0;
        if (Needrefresh == true)
        {
            int Count = 0;
            String Query = "";
            Statement ExecStat1;
            try
            {
                ExecStat1 = ConnectValue.createStatement();
                Query = "describe " + Selectedtable + ";";
                AttributesRs = ExecStat1.executeQuery(Query);
                String[] Field = getResultSetByAttri(AttributesRs, "Field");
                ExecStat1 = ConnectValue.createStatement();
                Query = "select * from " + Selectedtable + ";";
                Rs = ExecStat1.executeQuery(Query);
                Count = this.getRowNumOfResultSet(Rs);
                System.out.println("rowCount: " + Count);
                // listData = new String[count + 1];
                // column = new Object[field.length];
                String Temp = "";
                VColumn = new Vector<String>();
                for (int ColumnIndex = 0; ColumnIndex < Field.length; ColumnIndex++)
                {
                    // column[n] = field[n];
                    Temp = Field[ColumnIndex] + "||" + Temp;
                    VColumn.add(Field[ColumnIndex]);
                }
                // listData[i++] = temp;
                int InnerIndex = 0;
                // row = new Object[count][field.length];
                VRow = new Vector<Vector>();
                while (Rs.next())
                {
                    Temp = "";
                    Vector<String> VTemporary = new Vector<String>();
                    for (int ColumnIndex = 0; ColumnIndex < Field.length; ColumnIndex++)
                    {
                        Temp = Rs.getString(Field[ColumnIndex]) + "||" + Temp;
                        // row[j][n] = rs.getString(field[n]);
                        VTemporary.add(Rs.getString(Field[ColumnIndex]));
                    }
                    VRow.add(VTemporary);
                    InnerIndex++;
                    // listData[i++] = temp;
                }
                Atm = new MyTableModel(); // new
                Atm.setDataVector(VRow, VColumn);
                Table = new JTable(Atm);
                Con.remove(Sp);
                Table.setAutoscrolls(true);
                Table.setShowHorizontalLines(true);
                // table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
                Sp = new JScrollPane(Table);
                Con.add(Sp, BorderLayout.CENTER);
                validate();
            }
            catch (SQLException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
            System.out.println(Selectedtable);
        }

        if (!Input.trim().equals("") && O == Search)
        {
            /*
            In other words, to get to the cell at row 1, column 5:
((Vector)getDataVector().elementAt(1)).elementAt(5);
            */
            Vector TableData = Atm.getDataVector();
            int Row = 0, Radius = 0;
            boolean Find = false, AtEnd = false;
            if (Table.getSelectedRow() != -1)
            {
                Radius = Table.getSelectedRow() + 1;
                if (Radius == Table.getRowCount())
                {
                    JOptionPane.showMessageDialog(this, "Reach the end of the table!Start over!");
                    AtEnd = true;
                    Table.changeSelection(0, 0, false, false);
                    Table.clearSelection();
                    Radius = 0;
                }
            }
            for (Row = Radius; Row < Atm.getRowCount(); Row++)
            {
                for (int Column = 0; Column < Atm.getColumnCount(); Column++)
                {
                    String Cell = (String)((Vector)TableData.elementAt(Row)).elementAt(Column);

                    if (Cell.trim().equalsIgnoreCase(Input.trim()))
                    {
                        Table.changeSelection(Row, 0, false, false);
                        Find = true;
                        break;
                    }
                }
                if (Find)
                    break;
            }
            if (AtEnd)
            {
                Table.changeSelection(0, 0, false, false);
                Table.clearSelection();
            }
            if (!Find)
            {
                JOptionPane.showMessageDialog(this, "Sorry!No Match!!!");
                Table.changeSelection(0, 0, false, false);
                Table.clearSelection();
            }
        }
    }

    private int getRowNumOfResultSet(ResultSet Rs)
    {
        int CountRow = 0;
        try
        {
            Rs.last();
            CountRow = Rs.getRow();
            Rs.beforeFirst();
        }
        catch (SQLException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        return CountRow;
    }

    private String[] getResultSetByAttri(ResultSet Rs, String Attribute)
    {
        int InnerIndex = 0;
        int Index = this.getRowNumOfResultSet(Rs);
        String[] StringArray = new String[Index];
        try
        {
            while (Rs.next())
            {
                StringArray[InnerIndex] = Rs.getString(Attribute);
                InnerIndex++;
            }
        }
        catch (SQLException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        return StringArray;
        // String
    }

    @Override public void editingCanceled(ChangeEvent Argument0)
    {
        // TODO Auto-generated method stub
    }

    @Override public void editingStopped(ChangeEvent Argument0)
    {
        // TODO Auto-generated method stub
        //		Object value = ce.getCellEditorValue();
        //		int irow = table.getSelectedRow();
        //
        //		currentSelectedRow = table.getSelectedRow();
        //		int iColumn = table.getSelectedColumn();
        //		atm.setValueAt(value, irow, iColumn);
        //		table.setModel(atm);
        //		newID=Integer.parseInt(atm.getValueAt(irow, 0).toString());
        //
        //		System.out.println("row edited:" + irow);
        //		System.out.println("Column edited:" + iColumn);
        //		System.out.println("New value:" + value);
    }

    private class MyTableModel extends DefaultTableModel
    {
        public MyTableModel()
        {
            super();
        }

        public boolean isCellEditable(int RowIndex, int ColumnIndex)
        {

            if (RowIndex == CurrentRowbeModified)
            {
                return true;
            }
            //			  return false;//all the table can not be edited
            // 表格可编辑
            return true;
        }
    }

    private class RenameTable extends JFrame implements ActionListener
    {

        private JLabel Label[];
        private JTextField[] Text;
        private JLabel Oldtablename;
        private JTextField Newtablename;
        private JPanel Pointer, PSouth1, PNorth1;
        private JButton Confirm;
        private int Count = 0;
        private Connection ConnectValue;
        private String[] OldfieldName = null;
        private String OldTableName = "";
        private PreparedStatement Prestate1, Prestate2;
        private String[] OldTypes = null;

        public RenameTable(Connection Mycon, String SelectedTable, String[] FieldName, String[] Types)
        {
            super("修改表信息 " + SelectedTable);
            OldfieldName = FieldName;
            OldTableName = SelectedTable;
            ConnectValue = Mycon;
            OldTypes = Types;
            Count = FieldName.length;
            this.setLocation(200, 300);
            this.setSize(400, 200);
            GridLayout Glo = new GridLayout(Count + 1, 2);
            Label = new JLabel[Count];
            Text = new JTextField[Count];
            Pointer = new JPanel();
            Pointer.setLayout(Glo);
            Oldtablename = new JLabel("表名: " + SelectedTable);
            Oldtablename.setForeground(Color.red);
            Newtablename = new JTextField(SelectedTable);
            Newtablename.selectAll();
            Newtablename.setSelectedTextColor(Color.BLUE);
            Pointer.add(Oldtablename);
            Pointer.add(Newtablename);
            for (int Index = 0; Index < Count; Index++)
            {
                Label[Index] = new JLabel("列 " + (Index + 1) + ": " + FieldName[Index] + " " + Types[Index] + "");
                Label[Index].setForeground(Color.red);
                Text[Index] = new JTextField(FieldName[Index] + " " + Types[Index] + "");
                Text[Index].setName(FieldName[Index]);
                Pointer.add(Label[Index]);
                Pointer.add(Text[Index]);
            }

            Confirm = new JButton("确定");
            Confirm.addActionListener(this);
            PSouth1 = new JPanel();
            PSouth1.add(Confirm);
            PSouth1.setBackground(Color.yellow);
            PNorth1 = new JPanel();
            GridLayout Glo1 = new GridLayout(1, 2);
            PNorth1.setLayout(Glo1);
            PNorth1.add(new JLabel("旧："));
            PNorth1.add(new JLabel("新："));
            PNorth1.setBackground(Color.yellow);
            Container Con = this.getContentPane();
            Con.add(Pointer, BorderLayout.CENTER);
            Con.add(PSouth1, BorderLayout.SOUTH);
            Con.add(PNorth1, BorderLayout.NORTH);
            Con.validate();
            this.setVisible(true);
        }

        private String[] getInputField()
        {
            String[] Input = new String[Count];

            for (int Index = 0; Index < Count; Index++)
            {
                Input[Index] = Text[Index].getText();
            }

            return Input;
        }

        @Override public void actionPerformed(ActionEvent Argument0)
        {
            if (Argument0.getSource() == Confirm)
            {
                // ALTER TABLE table_name CHANGE old_field_name new_field_name field_type;
                // alter table t1 rename t2;
                // System.out.println("sssss"+newtablename.getText()+"tttt");
                boolean CanHide = true;
                Prestate2 = this.RenameFieldPreStat(OldTableName);
                String[] NewFieldName = null;
                try
                {

                    NewFieldName = this.getInputField();
                    Prestate2.executeUpdate();
                    Vector NewColumn = new Vector();
                    for (int InnerIndex = 0; InnerIndex < NewFieldName.length; InnerIndex++)
                    {
                        if (!NewFieldName[InnerIndex].equals(""))
                        {
                            String[] Temp = NewFieldName[InnerIndex].trim().split(" ");
                            NewColumn.add(Temp[0]);
                        }
                        else
                            NewColumn.add(OldfieldName[InnerIndex]);
                    }
                    Atm.setDataVector(VRow, NewColumn);
                }
                catch (SQLException FifthValue)
                {
                    // TODO Auto-generated catch block
                    // e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "出错啦，请重试!");
                    CanHide = false;
                }

                // rename table
                String NewTabName = Newtablename.getText().trim();
                if (!NewTabName.equals(""))
                {

                    Prestate1 = this.RenameTablePreStat(OldTableName);
                    try
                    {

                        Prestate1.executeUpdate();
                        System.out.println("Oldname of Table: " + OldTableName);
                        System.out.println("New name of Table: " + NewTabName);
                        FourthValue.setSelectedIndex(0);
                        FourthValue.removeItem(OldTableName);
                        FourthValue.addItem(NewTabName);
                        FourthValue.setSelectedItem(NewTabName);
                    }
                    catch (SQLException FifthValue)
                    {
                        // TODO Auto-generated catch block
                        JOptionPane.showMessageDialog(this, "Something wrong with the new table name!");
                        Newtablename.selectAll();
                        CanHide = false;
                    }
                }
                FourthValue.updateUI();
                Table.updateUI();
                // d.validate();
                validate();
                if (CanHide)
                    this.setVisible(false);
            }
        }

        private PreparedStatement RenameTablePreStat(String CurrentTable)
        {
            PreparedStatement AddStat = null;
            String Prequery = "";
            String NewTabName = Newtablename.getText().trim();
            try
            {
                if (!NewTabName.equals(""))
                    Prequery = "ALTER TABLE " + CurrentTable + " rename " + NewTabName + ";";
                else
                    Prequery = "ALTER TABLE " + CurrentTable + " rename " + CurrentTable + ";";

                System.out.println(Prequery);
                StringSql = Prequery;
                ArrayListAllSql.add(Prequery);
                AddStat = ConnectValue.prepareStatement(Prequery);
            }
            catch (SQLException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
            return AddStat;
        }

        private PreparedStatement RenameFieldPreStat(String CurrentTable)
        { // »¹Ã»¸Ä
            // ALTER TABLE table_name CHANGE old_field_name new_field_name field_type;
            PreparedStatement AddStat = null;
            String Prequery1 = "";
            String Prequery = "";
            String TempQ1 = "";
            String[] NewFieldName = null;

            try
            {
                String[] Field = OldfieldName;
                NewFieldName = this.getInputField();

                Prequery1 = "ALTER TABLE " + CurrentTable;
                for (int SeventhValue = 0; SeventhValue < Field.length; SeventhValue++)
                {
                    NewFieldName[SeventhValue] = NewFieldName[SeventhValue].trim();
                    if (NewFieldName[SeventhValue].equals(""))
                        TempQ1 = TempQ1 + " CHANGE " + Field[SeventhValue] + " " + Field[SeventhValue] + " " +
                                 OldTypes[SeventhValue];
                    else if (NewFieldName[SeventhValue].contains(" "))
                    {

                        TempQ1 = TempQ1 + " CHANGE " + Field[SeventhValue] + " " + NewFieldName[SeventhValue];
                    }
                    else
                    {
                        TempQ1 = TempQ1 + " CHANGE " + Field[SeventhValue] + " " + NewFieldName[SeventhValue] + " " +
                                 OldTypes[SeventhValue];
                    }
                    if (SeventhValue != (Field.length - 1))
                    {
                        TempQ1 = TempQ1 + ",";
                    }
                }

                Prequery = Prequery1 + TempQ1 + ";";
                System.out.println(Prequery);
                StringSql = Prequery;
                ArrayListAllSql.add(Prequery);
                AddStat = ConnectValue.prepareStatement(Prequery);
            }
            catch (SQLException E1)
            {
                // TODO Auto-generated catch block
                E1.printStackTrace();
            }
            return AddStat;
        }
    }
}
