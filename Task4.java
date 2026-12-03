import java.util.Random;
import java.io.*;
import java.util.*; 

public class Task4{
    //Starts painting by largest brush first
    //layers collects strokes of a given size
    //returns number of strokes drawn for a given image.
    public static int paint(ImagePPM image, ImagePPM baselayer, int[][][][] brushes, double[][] magMap,
                            double[][] angle, double density, Image[] layers, Random rand, 
                            int[][] allow)
    {
        int x,y,tries,drawn,s,k,a;
        int total = 0;
        int sizes = brushes.length;
        int angles = brushes[0].length;
        double pixels = (double)image.width * image.height;

        for (s=0; s<sizes; s++)
        {
            //N = P x D x 2^s random positions for size tha tloop is on
            tries = (int)(pixels* density *Math.pow(2, s));
            drawn = 0;
            for (k=0; k<tries; k++)
            {
                x = rand.nextInt(image.width);
                y = rand.nextInt(image.height);
                
                if (allow[x][y]==1 && paintSize(magMap[x][y], sizes)==s){//only use this size where edge strength needs it
                    a = paintAngle(angle[x][y], angles);
                    if (layPaint(image,baselayer, brushes[s][a],x,y, layers[s])){
                        drawn++;
                    }
                }
            }
            System.out.println("size "+s+": "+tries+" positions, "+drawn+" strokes drawn");
            total +=drawn;
        }
        return total;
    }

    //find direction tha a stroke needs to be rotated in order to paint and look the best
    //running paint strokes at 90 degrees to the edge direction. 
    public static int paintSize(double edgeMag, int sizes)
    {
        int s = (int)(edgeMag * sizes / 256); //equal bands of 0-255
        if (s>sizes-1){
            s = sizes-1;
        }
        return s;
    }

    public static int paintAngle(double edgeAngle, int angles)
    {
        double direction = (edgeAngle + Math.PI / 2);
        if (direction < 0){
            direction += 2*Math.PI;
        }
        
        return (int)Math.round( direction * angles / (2 * Math.PI)) % angles; // nearest of the angles (16 wraps to 0)
    }

    public static boolean layPaint(ImagePPM image, ImagePPM baselayer, int[][] brush,
                                    int x, int y, Image layer)
    {
        int bx,by,px,py, c;
        int m= brush.length;
        int half = m/ 2;
        int count = 0;
        double[] sum = new double[3];
        int[] colour = new int[3];
        double before = 0;
        double after = 0;

        //mean colour of the input under the brush, ignoring parts outside the image
        for (bx=0; bx<m; bx++){
            for (by=0; by<m; by++)
            {
                px =x + bx -half;
                py =y + by -half;
                if (brush[bx][by]==1 && px>=0 && px<image.width && py>=0 && py<image.height){ //bresh pixel inside image
                    for (c=0; c<3; c++){
                        sum[c] += image.pixels[c][px][py];
                    }
                    count++;
                }
            }
        }
        if (count == 0){
            return false;
        }
        for (c=0; c<3; c++){
            colour[c] = (int)Math.round(sum[c]/ count);
        }

        //absolute rgb difference from the input, before and after stroke of paint, used to decide wether it is
        // 'worth' laying the paint
        //Worthiness measured by rgb difference to input image
        for (bx=0; bx<m; bx++){
            for (by=0; by<m; by++)
            {
                px =x + bx -half;
                py =y + by -half;
                if (brush[bx][by]==1 && px>=0 && px<image.width && py>=0 && py<image.height){ //
                    for (c=0; c<3; c++){
                        before += Math.abs(image.pixels[c][px][py] -baselayer.pixels[c][px][py]);
                        after += Math.abs(image.pixels[c][px][py] -colour[c]);
                    }
                }
            }
        }
        if (after >= before){
            return false;
        }

        //this stroke of paint is now "worth it"
        for (bx=0; bx<m; bx++){
            for (by=0; by<m; by++)
            {
                px =x + bx -half;
                py =y + by -half;
                if (brush[bx][by]==1 && px>=0 && px<image.width && py>=0 && py<image.height){
                    for (c=0; c<3; c++){
                        baselayer.pixels[c][px][py] = colour[c];
                    }
                    layer.pixels[px][py] = (colour[0] + colour[1] + colour[2]) / 3; //draw paint stroke ontop of baselayer in gray on it's layer
                }
            }
        }
        return true;   
    }

    public static Image[] makeLayers(int sizes, int width, int height)
    {
        int s;
        Image[] layers =new Image[sizes];

        for (s=0; s<sizes; s++){
            layers[s] =new Image(255, width, height);
        }
        return layers;
    }
}