import java.io.*;
import java.util.*; 

public class Task1{

    public static double[][] sobelEdgeMag(ImagePPM image) //Sobel magnitude over pyramid
                                                          // Max of rgb per level
    {
        int x, y, c;
        int width = image.width;
        int height = image.height;
        double[][][] level  = new double[3][][];
        int pLevels = 0;
        double[][] maxLevel;
        
        double[][] mag, upsample;
        double[][] total = new double[width][height];
        boolean stop =  false;

        for (c=0; c<3; c++)
        {
            level[c] = isoChannel(image, c); // 
        }
            
        while (!stop) // one pass per level
        {
            maxLevel = sobelMag(level[0]);
            for (c=1; c<3; c++)
            {
                mag = sobelMag(level[c]);
                for (x=0; x<maxLevel.length; x++){
                    for (y=0; y<maxLevel[0].length; y++)
                    {
                        maxLevel[x][y] = Math.max(maxLevel[x][y], mag[x][y]); //strongest of rgb
                    }
                }
            }

            upsample = bilinear(maxLevel, width, height);
            for (x=0; x<width; x++){
                for (y=0; y<height; y++)
                {
                    total[x][y] += upsample[x][y];    
                }
            }
            pLevels++;

            if (Math.min(level[0].length / 2, level[0][0].length / 2) < 20){ //stop if nexrt level is under 20px
                stop = true;
            }
            else{
                for (c=0; c<3; c++){
                    level[c] = imgHalve(level[c]);
                }
            }
        }
        System.out.println("pyramid levels:"+pLevels);
        return total;
    }

    public static double[][] isoChannel(ImagePPM image, int c) //isolates a colour channel into its own array
    {
        int x,y;
        double[][] isoResult = new double[image.width][image.height];

        for (x = 0; x<image.width; x++){
            for (y = 0; y<image.height; y++)
            {
                isoResult[x][y] = image.pixels[c][x][y];
            }
        }
        return isoResult;
    }

    public static double[][] imgHalve(double[][] g) //halving image, making new pixels equal to 2x2 block,
                                                    // when given odd width or height, drops last col/row
    {
        int x,y;
        int width = g.length / 2;
        int height = g[0].length / 2;
        double[][] halfResult = new double[width][height];

        for (x=0; x<width; x++){ 
                for (y=0; y<height; y++)
                {
                    halfResult[x][y] = (g[2*x][2*y] + g[2*x+1][2*y] + g[2*x][2*y+1] + g[2*x+1][2*y+1]) / 4; // averaging a 2x2
                }
            }
        return halfResult;
    }

    public static double[][] sobelMag(double[][] g)
    {
        int x,y;
        int width = g.length;
        int height = g[0].length;
        double[][] kernelX = new double[][] {{1,0,-1},{2,0,-2},{1,0,-1}};
        double[][] kernelY = new double[][] {{1,2,1},{0,0,0},{-1,-2,-1}};
        double[][] gx, gy;
        double[][] semResult = new double[width][height];

        gx = Task2.convolve(g, kernelX);
        gy = Task2.convolve(g, kernelY);

        for (x=1; x<width-1; x++){
            for (y=1; y<height-1; y++)
            {
                semResult[x][y] = Math.sqrt(gx[x][y] * gx[x][y] + gy[x][y] * gy[x][y]);
            }
        }
        return semResult;
    }

    public static double[][] bilinear(double[][] g, int nWidth, int nHeight) //interpolation from given array size to new width and height
    {
        int x,y,x0,y0,x1,y1;
        int width = g.length;
        int height = g[0].length;
        double u,v,a,b;
        double[][] bilResult = new double[nWidth][nHeight];

        for (x=0; x<nWidth; x++){ 
            for (y=0; y<nHeight; y++) 
            {
                u = (x+0.5) * width/nWidth- 0.5; // pixel center mapped onto small img
                v = (y+0.5) * height/nHeight- 0.5;
                
                if (u < 0){
                    u=0;
                }
                if (u>width-1){
                    u=width-1;
                }
                if (v < 0){
                    v=0;
                }
                if (v>height-1){
                    v=height-1;
                }

                x0 = (int)u;
                y0= (int)v;
                x1 = x0+1;
                y1 = y0+1;

                if (x1>width-1){
                    x1=width-1;
                }
                if (y1>height-1){
                    y1=height-1;
                }

                a = u-x0;
                b = v-y0;

                bilResult[x][y] = (1-a) * (1-b) * g[x0][y0] //weighted mix
                                + a * (1-b) * g[x1][y0]
                                + (1-a) * b * g[x0][y1]
                                + a * b * g[x1][y1];
            }
        }
        return bilResult;
    }


}