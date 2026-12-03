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
        int[][][][] elongBrushes = Task3.makeBrushes(Task3.readBrush(brElong), brSizes, brAngles); 
        for (int s=0; s<brSizes; s++){
            for(int a=0; a<brAngles; a++)
            {
                Task3.saveBrush(elongBrushes[s][a], "brush-"+s+"-"+a+".pgm");
            }
        }

        //
        //Task4
        //
        Random rand = new Random(0); //seeded painting
        int[][] wholeCanvas = new int[image.width][image.height]; //allowing whole image to painted
        for (int x = 0; x<image.width; x++){
            for (int y = 0; y<image.height; y++){
                wholeCanvas[x][y] = 1;
            }
        }
        ImagePPM painting = new ImagePPM(255, image.width, image.height); //black background intially
        Image[] paintLayers = Task4.makeLayers(brSizes, image.width, image.height);
        int paintNumber = Task4.paint(image, painting, compactBrushes, magMap, angle, density, paintLayers, rand, wholeCanvas);
        System.out.println("result.ppm: "+paintNumber+" strokes");
        painting.WritePPM("result.ppm");


    
        //
        //Task5
        //
        double[][] diffOfGaussainMap = Util.rescale(Task5.diffOfGaussian(grayscale));
        Util.writeSaveMap(diffOfGaussainMap, "DoG.pgm");
        double[][] diffOfGaussianThreshold = Task5.threshold(diffOfGaussainMap, 64);
        Util.writeSaveMap(diffOfGaussianThreshold, "DoGthresh.pgm");

        //
        //Task6
        //
        int[][] smoothArea= Task6.selectArea(diffOfGaussianThreshold,  0);
        int[][] detailArea= Task6.selectArea(diffOfGaussianThreshold,  255);
        ImagePPM improved = new ImagePPM(255, image.width, image.height); //new black background
        Image[] compactLayers = Task4.makeLayers(brSizes, image.width, image.height);
        Image[] elongLayers = Task4.makeLayers(brSizes, image.width, image.height);

        //pass 1 - compact brush in smooth areas (at given density).
        int compactNum = Task4.paint(image, improved, compactBrushes, magMap, angle, density, compactLayers, rand, smoothArea);
        //pass 2 -elongated brush in detailed areas, on top. (at twice the density)
        int elongNum = Task4.paint(image, improved, elongBrushes, magMap, angle, 2 * density, elongLayers, rand, detailArea);
        System.out.println("result-improved.ppm: " +compactNum+" compact and " +elongNum+" elongated strokes");
        improved.WritePPM("result-improved.ppm");
        Task6.saveLayers(compactLayers, "compact");
        Task6.saveLayers(elongLayers, "elongated");



        //
        //Task7
        //
        int brWidth = Task3.readBrush(brElong).length; //width of the original elongated brush
                                                       // sets the curved stroke thickness
        ImagePPM extendedImage = Task7.extended(image,  magMap, angle, compactBrushes, elongBrushes, smoothArea, detailArea, density, brWidth);
        extendedImage.WritePPM("result-extended.ppm");
    }
}
