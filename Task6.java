import java.io.*;
import java.util.*; 

public class Task6{
    //1 where thresholded diff of gaussian=value (0=smooth areas, 255=detailed areas), 0 elsewhere
    //used as the  'allowed' positions for one of the two painting passes
    public static int[][] selectArea(double[][] diffOfGaussianThreshold, double val)
    {
        int x,y;
        int[][] area = new int[diffOfGaussianThreshold.length][diffOfGaussianThreshold[0].length];

        for (x=0;x<diffOfGaussianThreshold.length; x++){
            for (y=0;y<diffOfGaussianThreshold[0].length; y++)
            {
                if (diffOfGaussianThreshold[x][y] == val){
                    area[x][y] = 1;
                }
            }
        }
        return area;
    }



    //saving one intermediate image per brush size.
    public static void saveLayers(Image[] layers, String shape)
    {
        int s;

        for (s=0;s<layers.length; s++){
            layers[s].WritePGM("intermediate-" +shape+"-" +s+".pgm");
        }
    }
}