import java.io.*;
import java.util.*; 

public class Task3{
    public static int[][] readBrush(String brName)
    {
        int x, y;
        Image brush = new Image();
        brush.ReadPGM(brName);
        if (brush.width ==0){
            System.out.println("Cannot read brush image. Please check:"+brName);
            System.exit(-1);
        }

        int width = brush.width;
        int height = brush.height;
        int[][]brMask = new int[width][height];

        for (x=0; x<width; x++){
            for (y=0; y<height; y++)
            {
                if (brush.pixels[x][y] < 128){ // dark pixels are brush
                   brMask[x][y] = 1;
                }
            }
        } 
        return brMask;
    }

    public static int[][][][] makeBrushes(int[][] brMask, int sizes, int angles)
    {
        int s,a,n;
        int[][] scaled;
        int[][][][] brushes = new int[sizes][angles][][];

        for (s=0; s<sizes; s++)
        {
            
            n = brMask.length * (sizes-s) / sizes;
            scaled = scale(brMask, n);
            for (a=0; a<angles; a++)
            {
                brushes[s][a] = rotate(scaled, a*2 * Math.PI / angles); //a * 22.5 deg
            }
        }
        return brushes;
    }

    //nearest neighbour, scaling to to nxn
    public static int[][] scale(int[][] brMask, int n)
    {
        int x, y;
        int w =brMask.length;
        int[][] scaleResult = new int[n][n];

        for (x=0; x<n; x++){
            for (y=0; y<n; y++)
            {
                //source pixel whose area contains this pixel's centre
    
                scaleResult[x][y] =brMask[(int)((x+0.5) * w/ n)][(int)((y+0.5) * w / n)];
            }
        }
        return scaleResult;
    }

    public static int[][] rotate(int[][] brMask, double angle)
    {
        int x,y,xs,ys;
        int n =brMask.length;
        double cosA =Math.cos(angle);
        double sinA =Math.sin(angle);

        //needs to be big enought to fit original at 45 degrees,
        // so kept the same odd/even as n.
        int m = (int)Math.ceil(n*Math.sqrt(2));
        if ((m-n) % 2== 1){
            m++;
        }
        double cIn= (n-1) /2.0;
        double cOut= (m-1) /2.0;
        int[][] rotResult = new int[m][m];

        for (x=0; x<m; x++){
            for (y=0; y<m; y++)
            {
                xs = (int)Math.round(cIn+(x-cOut) * cosA+(y-cOut) * sinA);
                ys = (int)Math.round(cIn-(x-cOut) * sinA+(y-cOut) * cosA);
                if (xs>=0 && xs<n && ys>=0 && ys<n){ //anything outside source stays background
                    rotResult[x][y] =brMask[xs][ys];
                }

            }
        }
        return rotResult;
    }

    public static void saveBrush(int[][] brMask, String saveName)
    {
        int x, y;
        double[][] m = new double[brMask.length][brMask[0].length];

        for (x =0; x<brMask.length; x++){
            for (y =0; y<brMask[0].length;y++)
            {
                if (brMask[x][y] ==1){
                    m[x][y] = 0;
                }
                else
                {
                    m[x][y] = 255;
                }
            }
        }
        Util.writeSaveMap(m, saveName);
    }
}