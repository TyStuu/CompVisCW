import java.io.*;
import java.util.*; 

public class Relaxation{
    public static void main(String[] args) throws java.io.IOException{
        if (args.length != 4)
        {
        System.out.println("Provide all necessary arguments: 'Relaxation.java infile_painterly infile_brush_compact infile_brush_elongated desnity'");
        System.exit(-1);
        }   

        String fileIn = args[0];
        String brCompact =args[1];
        String brElong =args[2];
        double density = Double.parseDouble(args[3]);

        ImagePPM image = new ImagePPM();
        image.ReadPPM(fileIn);
        if (image.width == 0) 
        {
            System.out.println("Cannot read input image. Please check: "+fileIn);
            System.exit(-1);
        }

        //
        //Task1
        //
        double[][] mag = Task1.sobelEdgeMag(image);
        double[][] magMap = Util.rescale(mag);
        Util.writeSaveMap(magMap, "sobelMag.pgm");

        //
        //Task2
        //
        double[][] grayscale = Task2.grayscale(image);
        double[][] angle = Task2.orientation(grayscale);
        double[][] directionMap = new double[image.width][image.height];
        for (int x = 0; x<image.width; x++){
            for (int y = 0; y<image.height; y++){
                directionMap[x][y] = (angle[x][y] + Math.PI);
                directionMap[x][y] = directionMap[x][y] *255 / (2 * Math.PI); //
            }
        }
        Util.writeSaveMap(directionMap, "sobelDir.pgm");

        //
        //Task3
        //
        int brSizes = 5;
        int brAngles = 16;
        int[][][][] compactBrushes = Task3.makeBrushes(Task3.readBrush(brCompact), brSizes, brAngles); 
        int[][][][] elongatedBrushes = Task3.makeBrushes(Task3.readBrush(brElong), brSizes, brAngles); 
        for (int s=0; s<brSizes; s++){
            for(int a=0; a<brAngles; a++)
            {
                Task3.saveBrush(elongatedBrushes[s][a], "brush-"+s+"-"+a+".pgm");
            }
        }
        //
        //Task4
        //

        //
        //Task5
        //

        //
        //Task6
        //

        //
        //Task7
        //
    }
}
