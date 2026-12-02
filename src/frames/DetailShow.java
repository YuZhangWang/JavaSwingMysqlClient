/*
 * @author: YuZhangWang
 * @date: 2026-12-03 03:34:08
 * @link: https://yuzhang.wang/
 */

package frames;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.table.*;

public class DetailShow extends JFrame
{
    /**
     *
     */
    private static final long serialVersionUID = -6518293763899472453L;

    public DetailShow(int SelectedId, String SelectedTable, Connection MyCon, Vector<String> SelectedColumn,
                      int SelectedRow)
    {
        super("Details about...");
        this.setLocation(300, 200);
        setSize(600, 300);
        Show Tb = new Show(SelectedId, SelectedTable, MyCon, SelectedColumn, SelectedRow);
        setContentPane(Tb);
        this.setVisible(true);
    }
}

class Show extends JPanel
{
    /**
     *
     */
    private static final long serialVersionUID = -3699430987029368323L;

    Show(int SelectedId, String SelectedTable, Connection MyCon, Vector<String> SelectedColumn, int SelectedRow)
    {
        setLayout(new BorderLayout());
        // Create data model
        DetailDataModel EModel = new DetailDataModel(SelectedId, SelectedTable, MyCon, SelectedColumn, SelectedRow);
        // Create/setup table
        JTable Table = new JTable(EModel);
        Table.setEnabled(false);
        // Place table in JScrollPane
        JScrollPane ScrollPane = new JScrollPane(Table);
        // Add to Screen
        add(ScrollPane, BorderLayout.CENTER);
    }
}

class DetailDataModel extends AbstractTableModel
{
    /**
     *
     */
    private static final long serialVersionUID = 8355228342165088075L;
    // By extending AbstractTableModel, instead of
    // implementing TableModel yourself,
    // AbstractTableModel takes care of
    // TableModelListener list management
    String Columns[] = {""};
    String Rows[][] = {{""}};
    int SId = 0;
    String STable = "";
    Connection MyConnect = null;
    private int NumberColumns = Columns.length;
    private int NumberRows = Rows.length;

    DetailDataModel(int SelectedId, String SelectedTable, Connection MyCon, Vector<String> SelectedColumn,
                    int SelectedRow)
    {
        SId = SelectedId;
        STable = SelectedTable;
        MyConnect = MyCon;
        String Query1 = "";
        ResultSet Rs;
        Statement ExecStat1;

        try
        {
            ExecStat1 = MyConnect.createStatement();
            if (STable.equalsIgnoreCase("movies"))
            {
                String Moviecolumns[] = {"MovieID", "Title", "Year", "Length", "Genres", "People", "People_role"};

                Query1 = "select Genres.Film_type from Genres,Type_of_movies,movies where movies.id=" + SId +
                         " and movies.id=Type_of_movies.movie_id and Type_of_movies.type_id=Genres.id;";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray4 = this.getResultSetByAttri(Rs, "Film_Type");
                int RowNumber = StringArray4.length;

                Query1 = "select movies_length.Film_length from movies_length,movies where movies.id=" + SId +
                         " and movies.id=movies_length.movie_id;";

                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray3 = this.getResultSetByAttri(Rs, "Film_length");
                if (RowNumber < StringArray3.length)
                {
                    RowNumber = StringArray3.length;
                }

                Query1 = "select people.name as peoplename,people_in_movies.people_role from "
                         + "people_in_movies,people,movies where movies.id=" + SId +
                         " and movies.id=people_in_movies.movie_id and people_in_movies.people_id=people.id;";

                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray5 = this.getResultSetByAttri(Rs, "peoplename");
                if (RowNumber < StringArray5.length)
                {
                    RowNumber = StringArray5.length;
                }
                String[] StringArray6 = this.getResultSetByAttri(Rs, "people_role");
                if (RowNumber < StringArray6.length)
                {
                    RowNumber = StringArray6.length;
                }

                Query1 = "select movies.id as movieid,title,year from movies where movies.id=" + SId + ";";

                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray0 = this.getResultSetByAttri(Rs, "movieid");
                if (RowNumber < StringArray0.length)
                {
                    RowNumber = StringArray0.length;
                }
                String[] StringArray2 = this.getResultSetByAttri(Rs, "year");
                String[] StringArray1 = this.getResultSetByAttri(Rs, "title");
                String[][] Newrows = new String[RowNumber + 1][Moviecolumns.length];
                Newrows = this.CopyArray(Newrows, 0, StringArray0);
                Newrows = this.CopyArray(Newrows, 1, StringArray1);
                Newrows = this.CopyArray(Newrows, 2, StringArray2);
                Newrows = this.CopyArray(Newrows, 3, StringArray3);
                Newrows = this.CopyArray(Newrows, 4, StringArray4);
                Newrows = this.CopyArray(Newrows, 5, StringArray5);
                Newrows = this.CopyArray(Newrows, 6, StringArray6);
                Rows = Newrows;
                Columns = Moviecolumns;
            }

            if (STable.equalsIgnoreCase("people"))
            {
                String Peoplecolumns[] = {"PeopleID", "Name", "Film_title", "People_role"};

                Query1 = "select people.id as PeopleID,people.name from people where people.id=" + SId + ";";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray0 = this.getResultSetByAttri(Rs, "PeopleID");
                int RowNumber = StringArray0.length;
                String[] StringArray1 = this.getResultSetByAttri(Rs, "name");
                RowNumber = StringArray1.length;

                Query1 = "select movies.Title as Film_title,people_in_movies.people_role from "
                         + "people_in_movies,movies where people_in_movies.people_id=" + SId +
                         " and people_in_movies.movie_id=movies.id;";

                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray2 = this.getResultSetByAttri(Rs, "Film_title");
                if (RowNumber < StringArray2.length)
                {
                    RowNumber = StringArray2.length;
                }

                String[] StringArray3 = this.getResultSetByAttri(Rs, "people_role");
                if (RowNumber < StringArray3.length)
                {
                    RowNumber = StringArray3.length;
                }

                String[][] Newrows = new String[RowNumber + 1][Peoplecolumns.length];
                Newrows = this.CopyArray(Newrows, 0, StringArray0);
                Newrows = this.CopyArray(Newrows, 1, StringArray1);
                Newrows = this.CopyArray(Newrows, 2, StringArray2);
                Newrows = this.CopyArray(Newrows, 3, StringArray3);
                Rows = Newrows;
                Columns = Peoplecolumns;
            }

            if (STable.equalsIgnoreCase("movies_length"))
            {
                String Tempcolumns[] = {"Movie_Title", "Film_length"};

                System.out.println(SelectedColumn);
                Query1 = "select movies.title as Movie_Title,movies_length.Film_length from movies,movies_length "
                         + "where movies_length.movie_id=movies.id and movies_length.movie_id=" +
                         SelectedColumn.elementAt(0) + ";";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray0 = this.getResultSetByAttri(Rs, "Movie_Title");
                int RowNumber = StringArray0.length;
                String[] StringArray1 = this.getResultSetByAttri(Rs, "Film_length");
                if (RowNumber < StringArray1.length)
                {
                    RowNumber = StringArray1.length;
                }
                String[][] Newrows = new String[RowNumber + 1][Tempcolumns.length];
                Newrows = this.CopyArray(Newrows, 0, StringArray0);
                Newrows = this.CopyArray(Newrows, 1, StringArray1);

                Rows = Newrows;
                Columns = Tempcolumns;
            }

            if (STable.equalsIgnoreCase("type_of_movies"))
            {
                String Tempcolumns[] = {"Movie_Title", "Genres"};

                System.out.println(SelectedColumn);
                Query1 =
                    "select DISTINCT movies.title as Movie_Title from movies,type_of_movies where "
                    + "type_of_movies.movie_id=movies.id and type_of_movies.movie_id=" + SelectedColumn.elementAt(0) +
                    ";";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray0 = this.getResultSetByAttri(Rs, "Movie_Title");
                int RowNumber = StringArray0.length;
                Query1 = "select DISTINCT genres.film_type as film_type from type_of_movies,genres where "
                         +
                         "type_of_movies.type_id=genres.id and type_of_movies.type_id=" + SelectedColumn.elementAt(1) +
                         ";";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray1 = this.getResultSetByAttri(Rs, "film_type");
                if (RowNumber < StringArray1.length)
                {
                    RowNumber = StringArray1.length;
                }
                String[][] Newrows = new String[RowNumber + 1][Tempcolumns.length];
                Newrows = this.CopyArray(Newrows, 0, StringArray0);
                Newrows = this.CopyArray(Newrows, 1, StringArray1);

                Rows = Newrows;
                Columns = Tempcolumns;
            }

            if (STable.equalsIgnoreCase("people_in_movies"))
            {
                String Tempcolumns[] = {"People_name", "Movie_title", "People_role"};

                System.out.println(SelectedColumn);
                Query1 = "select people.name as PeopleName, movies.title as Movie_Title,people_in_movies.people_role "
                         + "as people_role from movies,people,people_in_movies "
                         + "where people_in_movies.movie_id=movies.id and people_in_movies.movie_id=" +
                         SelectedColumn.elementAt(1) +
                         " and people_in_movies.people_id=people.id and people_in_movies.people_id=" +
                         SelectedColumn.elementAt(0)
                         /*
                         + " and people_in_movies.people_role='"
                         + selectedColumn.elementAt(2)+"'"
                         */
                         + ";";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray0 = this.getResultSetByAttri(Rs, "PeopleName");
                int RowNumber = StringArray0.length;
                String[] StringArray1 = this.getResultSetByAttri(Rs, "Movie_Title");
                if (RowNumber < StringArray1.length)
                {
                    RowNumber = StringArray1.length;
                }
                String[] StringArray2 = this.getResultSetByAttri(Rs, "people_role");
                if (RowNumber < StringArray2.length)
                {
                    RowNumber = StringArray2.length;
                }
                String[][] Newrows = new String[RowNumber + 1][Tempcolumns.length];
                Newrows = this.CopyArray(Newrows, 0, StringArray0);
                Newrows = this.CopyArray(Newrows, 1, StringArray1);
                Newrows = this.CopyArray(Newrows, 2, StringArray2);

                Rows = Newrows;
                Columns = Tempcolumns;
            }

            if (STable.equalsIgnoreCase("genres"))
            {
                String Genrescolumns[] = {"GenreID", "GenreName", "Film_title"};

                Query1 = "select genres.id as GenreID,Genres.Film_type as GenreName,movies.title as Film_title from "
                         + "Genres,Type_of_movies,movies where genres.id=" + SId +
                         " and genres.id=Type_of_movies.type_id and Type_of_movies.movie_id=movies.id;";
                Rs = ExecStat1.executeQuery(Query1);
                String[] StringArray0 = this.getResultSetByAttri(Rs, "GenreID");
                int RowNumber = StringArray0.length;
                String[] StringArray1 = this.getResultSetByAttri(Rs, "GenreName");
                RowNumber = StringArray1.length;
                String[] StringArray2 = this.getResultSetByAttri(Rs, "Film_title");
                RowNumber = StringArray2.length;

                String[][] Newrows = new String[RowNumber + 1][Genrescolumns.length];
                Newrows = this.CopyArray(Newrows, 0, StringArray0);
                Newrows = this.CopyArray(Newrows, 1, StringArray1);
                Newrows = this.CopyArray(Newrows, 2, StringArray2);
                Rows = Newrows;
                Columns = Genrescolumns;
            }

            NumberColumns = Columns.length;
            NumberRows = Rows.length;
            this.setValueAt("Total Items: " + (NumberRows - 1), NumberRows - 1, NumberColumns - 1);
        }
        catch (SQLException E1)
        {
            // TODO Auto-generated catch block
            E1.printStackTrace();
        }
    }

    private String[][] CopyArray(String[][] Row, int Column, String[] OriginalArray)
    {
        int Length = OriginalArray.length;
        for (int Index = 0; Index < Length; Index++)
        {
            Row[Index][Column] = OriginalArray[Index];
        }
        return Row;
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

    public int getColumnCount()
    {
        return NumberColumns;
    }

    public int getRowCount()
    {
        return NumberRows;
    }

    public Object getValueAt(int Row, int Column)
    {
        return Rows[Row][Column];
    }

    public String getColumnName(int ColumnIndex)
    {
        return Columns[ColumnIndex];
    }

    public void setValueAt(Object AValue, int Row, int Column)
    {
        String CellValue;
        if (AValue instanceof String)
            CellValue = (String)AValue;
        else
            CellValue = AValue.toString();
        Rows[Row][Column] = CellValue;
        fireTableCellUpdated(Row, Column);
    }

    public boolean isCellEditable(int Row, int Column)
    {
        // first column is read-only
        return (Column != 0);
    }
}
