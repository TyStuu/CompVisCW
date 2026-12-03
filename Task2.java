import java.io.*;
import java.util.*; 

public class Task2{
    public static double[][] grayscale(ImagePPM image) //avg of rgb to make grayscale
    {
        int x,y;
        double[][] gs = new double[image.width][image.height];
        for (x = 0; x<image.width; x++){
            for (y = 0; y<image.height; y++)
            {
                gs[x][y] = (image.pixels[0][x][y] + image.pixels[1][x][y] + image.pixels[2][x][y])
                /3.0; 
            }
        }
        return gs;
    }

    //convolution with indexing of [row][col], 
    // if pixels are outside image, replaced by their nearest border pixel
    public static double[][] convolve(double[][] g, double[][] kernel)
    {
        int x, y, xx, yy, px ,py;
        int width = g.length;
        int height = g[0].length;
        int halfL = kernel.length / 2; //kernel center offset
        double sum;
        double[][] convResult = new double[width][height];
        
        for (x = 0; x<width; x++){
            for (y = 0; y<height; y++)
            {
                sum=0;
                for (xx=0; xx<kernel.length; xx++){
                    for (yy=0; yy<kernel.length; yy++){ 
                        px = x + xx - halfL;
                        py = y + yy - halfL;
                        if (px<0){
                            px = 0;
                        }
                        if (px > width-1){
                            px = width - 1;
                        }
                        if (py<0){
                            py = 0;
                        }
                        if (py > height-1){
                            py = height - 1;
                        }
                        
                        sum += kernel[yy][xx] * g[px][py];
                    }
                }
            convResult[x][y] = sum; 
            }
        }
        return convResult;
    }

    public static double[][] orientation(double[][] g)
    {
        int x, y;
        int width = g.length;
        int height = g[0].length;
        double[][] boxF = new double[5][5]; 
        double[][] kernelX = new double[][] {{1,0,-1},{2,0,-2},{1,0,-1}};
        double[][] kernelY = new double[][] {{1,2,1},{0,0,0},{-1,-2,-1}};
        double[][] smooth, gx, gy;
        double[][] angleResult = new double[width][height];

        //5x5 box filter 
        for (x=0; x<5; x++){
            for (y=0; y<5; y++)
            {
                boxF[y][x] = 1.0 / 25;
            }
        }
        smooth = convolve(g, boxF);

        //gx horizontal (l-r), gy vertical (u-d)
        gx = convolve(smooth, kernelX);
        gy = convolve(smooth, kernelY);

        for (x=0; x<width; x++){
            for (y=0; y<height; y++)
            {
                angleResult[x][y] = Math.atan2(gy[x][y], gx[x][y]); //rad
            }
        }
        return angleResult;
    }
}