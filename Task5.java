import java.io.*;
import java.util.*; 

public class Task5{
    //absolute difference of gausians; avg of |G(s) - G(2s)| for s=1,2,4,8


    //blurs at 1 to 16, difference for 1 to 8
    public static double[][] diffOfGaussian(double[][] gray)
    {
        int x,y, i;
        int width =gray.length;
        int height =gray[0].length;
        double[][][] blurred = new double[5][][];
        double[][] total = new double[width][height];
        
        for (i= 0; i< 5; i++){
            blurred[i] = blur(gray, Math.pow(2, i)); //sigma 1,2,4,8,16
        }

        //absolute value of each difference
        for (i= 0; i< 4; i++){
            for (x=0; x<width; x++){
                for (y=0; y<height; y++)
                {
                    total[x][y] += Math.abs(blurred[i][x][y]-blurred[i+1][x][y]);
                }

            }
        }

        for (x=0; x<width; x++){
            for (y=0; y<height; y++)
            {
                total[x][y]=total[x][y] /4;
            }
        }
        return total;
    }


    //gaussian wights out to 3 sigma
    //scaled sum to 1
    public static double[] gaussian(double sigma)
    {
        int k;
        int r = (int)Math.ceil(3 * sigma);
        double sum = 0;
        double[] weights = new double[2*r +1];

        for (k=-r; k<=r; k++){
            weights[k+r] = Math.exp(-(k*k) / (2 * sigma*sigma)); //e^( -k^2 /2sigma^2)
            sum += weights[k+r];
        }
        for (k=0; k<weights.length;k++){
            weights[k] = weights[k]/sum;
        }
        return weights;
    }

    //gaussian blur along rows then columns
    //pixels outside the image are replaced by the nearest border pixel
    public static double[][] blur(double[][] g, double sigma)
    {
        int x,y, k,p;
        int width =g.length;
        int height =g[0].length;
        double[] weights = gaussian(sigma);
        int r =weights.length / 2;
        double sum;
        double[][] rows= new double[width][height];
        double[][] blurResult = new double[width][height];

        //rows
        for (x=0; x< width; x++){
            for (y=0; y<height; y++)
            {
                sum=0;
                for (k=-r ; k<=r; k++){
                    p = x+k;
                    if (p<0){
                        p=0;
                    }

                    if (p > width-1){
                        p =width-1;
                    }
                    sum += weights[k+r] * g[p][y];
                }
                rows[x][y] =sum;
            }
        }

        //columns
        for (x=0; x< width; x++){
            for (y=0; y<height; y++)
            {
                sum=0;
                for (k=-r ; k<=r; k++){
                    p = y+k;
                    if (p<0){
                        p=0;
                    }

                    if (p > height-1){
                        p =height-1;
                    }
                    sum += weights[k+r] * rows[x][p];
                }
                blurResult[x][y] =sum;
            }
        }
        return blurResult;
    }

    //255 where map is at or above t, 0 anywhere else
    public static double[][] threshold(double[][] m, double t)
    {
        int x,y;
        double[][] threshResult = new double[m.length][m[0].length];

        for (x=0; x <m.length; x++){
            for (y=0; y<m[0].length; y++)
            {
                if (m[x ][y] >= t){
                    threshResult[x][y] = 255;
                }
            }
        }
        return threshResult;
    }
}