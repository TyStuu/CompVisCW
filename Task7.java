import java.io.*;
import java.util.*;

public class Task7{
    //extention: Adds curved srokes of paint with semi transparency and finally
    // a colour gradient along curves.
    // Does this by replacing how elongated strokes along difference of gaussian 
    // thresholded areas are drawn. The paint strokes bend to follow edges.

    public static ImagePPM extended(ImagePPM image, double[][] magMap, double[][] angle,
                                    int[][][][] compactBrushes, int[][][][] elongBrushes,
                                    int[][] smoothArea, int[][] detailArea, double density, int brWidth)
    {
        int compactNum,elongNum, curvedNum;
        int sizes = compactBrushes.length;
        double opacity = 0.7; //1=solid paint stroke, 0=invisible
        boolean gradient = true;
        
        Random rand = new Random(234);
        ImagePPM extendedImage =new ImagePPM(255, image.width, image.height); //black background initally

        System.out.println("(Task7) Doing compact pass:"); //same as task 6
        compactNum = Task4.paint(image,extendedImage,compactBrushes,magMap,angle, density,
                                 Task4.makeLayers(sizes,image.width,image.height), 
                                 rand, smoothArea);

        //copy of baselayer so both versions of pass 2 start from same picture
        //added in testing to see difference in 'painterly-ness'
        ImagePPM comparison = copybaselayer(extendedImage);

        //pass 2 (comparison ver). Just using task 6 elongated brush in detail areas
        System.out.println("(Task7 - Comparison) Doing elongated pass:");
        elongNum = Task4.paint(image,comparison,elongBrushes,magMap,angle, 2 * density,
                               Task4.makeLayers(sizes,image.width,image.height), 
                               new Random(235), detailArea);

        //pass 2 (curved ver). curved strokes in deail areas
        //same density and same seed. Both passes try the same random positions.
        System.out.println("(Task7) Doing curved pass:");
        curvedNum = paintCurved(image,extendedImage,magMap,angle,detailArea, 2 * density,
                                brWidth,sizes, opacity,gradient, new Random(235));

        //System.out.println("mean err per channel, elongated: "+meanAbsError(image,comparison)+" ("+(compactNum +elongNum)+" strokes)");
        //System.out.println("mean err per channel, curved: "+meanAbsError(image ,extendedImage)+" ("+(compactNum +curvedNum)+" strokes)");
        return extendedImage;
    }

    public static ImagePPM copybaselayer(ImagePPM baselayer)
    {
        int x,y,c;
        ImagePPM copy =new ImagePPM(255, baselayer.width, baselayer.height);

        for (c=0; c<3; c++){
            for (x=0; x<baselayer.width; x++){
                for (y=0; y<baselayer.height; y++)
                {

                    copy.pixels[c][x][y] = baselayer.pixels[c][x][y];
                }
            }
        }
        return copy;
    }

    /* 
    //Mean basolute difference between input and painting
    //Uses per pixel per channel 
    // (0 = perfect copy)
    public static double meanAbsError(ImagePPM image, ImagePPM baselayer)
    {
        int x,y,c;
        double sum=0;

        for (c=0; c<3; c++){
            for (x=0; x<image.width; x++){
                for (y=0; y<image.height; y++)
                {
                    sum += Math.abs(image.pixels[c][x][y]-baselayer.pixels[c][x][y]);
                }
            }
        }
        return sum /(3.0*image.width*image.height);
    }
    */


    //curved version of task 4. Sizes are the same and same N = P x D x 2^s random positoins
    //and same choice of size from edge strength of image. Each position starts a traced curved stroke
    //Returns number of strokes drawn
    public static int paintCurved(ImagePPM image, ImagePPM baselayer, double[][] magMap, double[][] angle,
                                  int[][] allow, double density, int brWidth, int sizes,
                                  double opacity,boolean gradient,Random rand)
    {
        int x,y,s, k, i, n, tries,drawn,ox,oy,bw,bh;
        int total = 0;
        int maxPoints = 10; //my longest stroke has 10 points, so 9 steps to get there
        double radius,minX,maxX,minY,maxY;
        double pixels = (double)image.width*image.height;
        double[] pointsX = new double[maxPoints]; //x of each raced point
        double[] pointsY = new double[maxPoints];
        double[][] dist,tPos;


        for (s=0; s<sizes; s++)
        {
            //half a stroke's width: an eighth of the brush width at this size.
            //This is about as thick as elongated brushes it replaces.
            //Made a lower cap at 1.5 since in test images small details were not very noticably changed
            //System.out.println("s" +s+" r:"+radius+ " opacity 0/0.75r/r: "+strokeOpacity(0, radius,opacity)+ " "+strokeOpacity(0.75 *radius, radius, opacity)+" "+strokeOpacity(radius, radius,opacity));
            radius = brWidth*(sizes- s)/ (double)sizes/ 8; //N = P x D x 2^s
            if (radius < 1.5){
                radius = 1.5;
            }

            tries = (int)(pixels*density*Math.pow(2, s));
            drawn = 0;
            for (k=0; k<tries; k++)
            {
                x = rand.nextInt(image.width); //rand col
                y = rand.nextInt(image.height); //rand row

                //same as task 4; only start a stroke of this size where edge strength needs it
                if (allow[x][y]==1 && Task4.paintSize(magMap[x][y], sizes)==s){
                    n = traceStroke(image, baselayer, magMap, angle, x,y, radius, pointsX,pointsY);

                    //single point is not eligble to be curved
                    if (n >= 2){
                        //make a box around points, wide enough for a curved stroke on every side
                        minX=pointsX[0];
                        maxX=pointsX[0];
                        minY=pointsY[0];
                        maxY=pointsY[0];
                        for (i=1; i<n; i++){
                            minX=Math.min(minX,pointsX[i]);
                            maxX=Math.max(maxX,pointsX[i]);
                            minY=Math.min(minY,pointsY[i]);

                            maxY=Math.max(maxY,pointsY[i]);
                        }
                        ox=(int)Math.floor(minX -radius) - 1; //box left
                        oy=(int)Math.floor(minY -radius) - 1; //top
                        bw=(int)Math.ceil(maxX +radius) + 2-ox; //width
                        bh=(int)Math.ceil(maxY +radius) + 2-oy;//height
                        //pixel dist to curve and position along it for this stroke only
                        dist = new double[bw][bh];
                        tPos = new double[bw][bh];
                        placeCurve(pointsX, pointsY, n,radius, dist, tPos, ox,oy);

                        if (layCurvedPaint(image, baselayer, dist, tPos, ox,oy, radius, opacity,gradient)){
                            drawn++;
                        }
                    }
                }
            }
            System.out.println("size " +s+": " +tries+" positions, "+drawn+" curved strokes drawn");
            total +=drawn;
        }
        return total;
    
    }

    //follow edge from (x,y), adding a point every 'radius' pixels
    //fills pointsX and pointsY and returns how many points stroke has
    public static int traceStroke(ImagePPM image, ImagePPM baselayer, double[][] magMap, double[][] angle,
                                   int x,int y, double radius, double[] pointsX,double[] pointsY)
    {
        int n,c, px,py;
        int minPoints = 3; //always allow a short stroke before stopping rule is used
        double flatEdge = 10; //
        double step = Math.max(radius, 2);
        double dx,dy, nextX,nextY,toCanvas,toStroke;
        double prevDx = 0;
        double prevDy = 0;
        int[] strokeColour =new int[3];

        // colour that the stroke is aiming for while it is traced
        //  the input colour where it starts
        for (c=0; c<3; c++){
            strokeColour[c] = image.pixels[c][x][y];
        }
        pointsX[0]=x;
        pointsY[0]=y;
        n = 1;

        while (n<pointsX.length)
        {
            px=(int)Math.round(pointsX[n-1]);
            py=(int)Math.round(pointsY[n-1]);

            //diirection along edge
            // task2 angle points across the edge so have to turn it 90 degrees
            dx=Math.cos(angle[px][py] + Math.PI /2);
            dy=Math.sin(angle[px][py] + Math.PI /2);

            //where there is hardly any edge the angle tended to be unreliable when testing
            // new apporach of carrying straight on instead
            if (n>1 &&magMap[px][py]<flatEdge){
                dx=prevDx;
                dy=prevDy;
            }
            

            //taking edge so that it doesn't double back on last step
            if (dx*prevDx + dy*prevDy < 0){
                dx=-dx;
                dy=-dy;
            }

            nextX=pointsX[n-1] + step*dx;
            nextY=pointsY[n-1] + step*dy;
            px=(int)Math.round(nextX);
            py=(int)Math.round(nextY);

            //stop at edge of image
            if (px<0 || px>=image.width || py<0 || py>=image.height){
                //System.out.println("stop edge, points:"  +n);
                break;
            }

            //stopping rule from hertzmann (1998), see report; when baselayer is intially closer to the input than the stroke colour would be
            //carrying on would only make the painting 'worse'
            if (n>=minPoints){
                toCanvas=0; //canvas vs stroke
                toStroke=0; 
                for (c=0; c<3; c++){
                    toCanvas +=Math.abs(image.pixels[c][px][py]-baselayer.pixels[c][px][py]);
                    toStroke +=Math.abs(image.pixels[c][px][py]-strokeColour[c]);
                }
                if (toCanvas<toStroke){
                    //System.out.println("stop canvas closer, points:"+n);
                    break;
                }
            }

            pointsX[n]=nextX;
            pointsY[n]=nextY;
            prevDx=dx;
            prevDy=dy;
            n++;
        }

        return n;
    }

    //smooth traced points into a curve.
    //Then, recording for every pixel in the stroke's box how far is it from curve
    // and how far along the stroke its nearest curve point is (tPos, 0 to 1)
    //
    //Curve is a chain of quadratic bezier pieces in the form:
    // B(u)=(1-u)^2 A + 2(1-u)u B+u^2 C (for u from 0 to 1.)
    //Bends towards points between them so that pieces joiin smoothly and curves pass close to points
    public static void placeCurve(double[] pointsX, double[] pointsY, int n,double radius,
                                double[][] dist, double[][] tPos, int ox,int oy)
    {
        int i,j,k, x,y;
        int pieces = n;
        double ax,ay,bx,by,cx,cy,u,sx,sy,lentgh, spacing;
        //starting with every pixel further away than th stroke reaches
        for (x=0; x<dist.length; x++){
            for (y=0; y<dist[0].length; y++)
            {
                dist[x][y] = radius+1;
            }
        }

        for (i=0; i<pieces;i++)
        {
            //start a, control b and end c of this piece
            if (i==0){
                //first piece so straight from first point to first midpoint
                ax=pointsX[0];
                ay=pointsY[0];
                cx=(pointsX[0] +pointsX[1]) /2;
                cy=(pointsY[0] +pointsY[1]) /2;
                bx=(ax+cx) /2;
                by=(ay+cy) /2;
            }
            else if (i==pieces-1){
                //last piece so straight from last midpoint to  last point
                ax=(pointsX[n-2] +pointsX[n-1]) /2;
                ay=(pointsY[n-2] +pointsY[n-1]) /2;
                cx=pointsX[n-1];
                cy=pointsY[n-1];
                bx=(ax+cx) /2;
                by=(ay+cy) /2;
            }
            else{
                //middle pieces so midpoint to midpoint while bending towards point i
                ax=(pointsX[i-1] +pointsX[i]) /2;
                ay=(pointsY[i-1] +pointsY[i]) /2;
                bx=pointsX[i];
                by=pointsY[i];
                cx=(pointsX[i] +pointsX[i+1]) /2;
                cy=(pointsY[i] +pointsY[i+1]) /2;
            }

            //sampling piece every 10th of radius 
            //For thin strokes sampling at least avery half px
            //Placeed discs join into a smooth stroke not wasting tiime on big ones
            lentgh=Math.sqrt((bx-ax)*(bx-ax)+(by-ay)*(by-ay)) + Math.sqrt((cx-bx)*(cx-bx)+(cy-by)*(cy-by));
            spacing=Math.max(0.5,radius/ 10); 
            k=(int)Math.ceil(lentgh/spacing)+1;
            for (j=0; j<=k; j++)
            {
                u=(double)j / k; //0 to 1 along this piece
                sx=(1-u)*(1-u)*ax + 2*(1-u)*u*bx + u*u*cx;
                sy=(1-u)*(1-u)*ay + 2*(1-u)*u*by + u*u*cy;
                //t runs from 0 at start of stroke to 1 at end
                placeDisc(dist,tPos,ox,oy,sx,sy,(i + u)/pieces, radius);
            }
        }
    }
    
    //one sample point on a curve
    //every pixel within radius of it keeps the smallest distance
    public static  void placeDisc(double[][] dist, double[][] tPos, int ox,int oy,
                            double sx,double sy,double t,double radius)
    {
        int x,y,bx,by, xStart,xEnd,yStart,yEnd;
        double d,dx,dy;

        //square of pixels around sample point that the disc can reach
        xStart =(int)Math.floor(sx-radius); 
        xEnd =(int)Math.ceil(sx+radius); 
        yStart =(int)Math.floor(sy-radius); 
        yEnd =(int)Math.ceil(sy+radius); 

        for (x=xStart; x<=xEnd; x++)
            {
            for (y=yStart; y<=yEnd; y++)
            {
                //position of this image pixel inside stroke box
                bx=x-ox;
                by=y-oy;
                //dist from this pixel to sample point
                dx=x-sx;
                dy=y-sy;
                d=Math.sqrt(dx*dx + dy*dy);
                //keep if sample is nearest one so far
                if (d<dist[bx][by]){
                    dist[bx][by]=d;
                    tPos[bx][by]=t;
                }
            }
        }
    }

    //colour stroke, test whether it helps, and blend it onto baselayer if it does
    //returns true if stroke was drawn
    public static boolean layCurvedPaint(ImagePPM image, ImagePPM baselayer, double[][] dist, double[][] tPos,
                                         int ox,int oy, double radius, double opacity, boolean gradient)
    {
        int bx,by,px,py,c;
        double a,t,blend;
        double firstWeight = 0;
        double secondWeight = 0;
        double before = 0;
        double after = 0;
        double[] firstSum =new double[3];
        double[] secondSum =new double[3];
        double[] firstHalf =new double[3];
        double[] secondHalf = new double[3];
        double[] startColour = new double[3];
        double[] endColour =new double[3];

        //1. colour
        //split stroke into its first half (t< 0.5) and its second half
        // and average the input colour under each half. 
        // each pixel is weighted by opacity.
        for (bx=0; bx<dist.length; bx++){
            for (by=0;by<dist[0].length; by++)
            {
                px =ox+bx;
                py =oy+by;
                a = strokeOpacity(dist[bx][by],radius,opacity);
                if (a>0 && px>=0 && px<image.width && py>=0 && py<image.height){
                    if (tPos[bx][by]<0.5){
                        firstWeight += a;
                        for (c=0; c<3; c++){
                            firstSum[c] += a*image.pixels[c][px][py];
                        }
                    }

                    else{
                        secondWeight +=a;
                        for (c=0; c<3; c++){
                            secondSum[c] +=a*image.pixels[c][px][py];
                        }
                    }
                }
            }
        }
        if (firstWeight+secondWeight == 0){
            return false;
        }

        for (c=0; c<3; c++){
            if (gradient && firstWeight>0 && secondWeight>0){
                firstHalf[c] =firstSum[c]/firstWeight;
                secondHalf[c] =secondSum[c]/secondWeight;
            }
            else{
                //no gradient = one flat colour (avg of whole stroke)
                firstHalf[c] =(firstSum[c]+secondSum[c]) /(firstWeight+secondWeight);
                secondHalf[c] =firstHalf[c];
            }

            //each half's avg belongs in the middle of the half at 1 quarter and 3 quaters
            //of the way along stroke.
            startColour[c] =firstHalf[c]-0.5*(secondHalf[c]-firstHalf[c]);
            endColour[c] =  secondHalf[c]+0.5*(secondHalf[c]-firstHalf[c]);

            //carrying line on was overshooting past 0 or 255 at ends
            //clipping values
            if (startColour[c]<0){
                startColour[c]=0;
            }
            if (startColour[c]>255){
                startColour[c]=255;
            }
            if (endColour[c]<0){
                endColour[c]=0;
            }
            if (endColour[c]>255){
                endColour[c]=255;
            }
        }

        //2. summed absolute rgb difference from input underneath a stroke before and after blending
        //a lower opacity allows baselayer to show through
        for (bx=0; bx<dist.length; bx++){
            for (by=0; by<dist[0].length; by++)
            {
                px=ox+bx;
                py=oy+by;
                a = strokeOpacity(dist[bx][by], radius, opacity);
                if (a>0 && px>=0 && px<image.width && py>=0 && py<image.height){
                    t = tPos[bx][by];
                    for (c=0; c<3; c++){
                        blend =a*((1-t)*startColour[c] +t*endColour[c]) + (1-a)*baselayer.pixels[c][px][py];
                        before+=Math.abs(image.pixels[c][px][py]-baselayer.pixels[c][px][py]);
                        after+=Math.abs(image.pixels[c][px][py]-blend);
                    }
                }
            }
        }
        //System.out.println("bef"+ before+" aft"+after);
        if (after >= before){
            return false;
        }


        //3. 'worth' laying the paint
        for (bx=0; bx<dist.length; bx++){
            for (by=0; by<dist[0].length; by++)
            {
                px=ox+bx;
                py=oy+by;
                a = strokeOpacity(dist[bx][by], radius, opacity);
                if (a>0 && px>=0 && px<image.width && py>=0 && py<image.height){
                    t = tPos[bx][by];
                    for (c=0; c<3; c++){
                        blend =a*((1-t)*startColour[c] +t*endColour[c]) + (1-a)*baselayer.pixels[c][px][py];
                        baselayer.pixels[c][px][py] = (int)Math.round(blend);
                    }
                }
            }
        }
        return true;
    }


    //opacity of stroke at distance d from it's center line
    //Full stroke opacity across the middle 50% of its width then it fades in a straight line to 0.
    public static double strokeOpacity(double d, double radius, double opacity)
    {
        double fade = 0.5 * radius;
        if (d >=radius){
            return 0;
        }
        if (d <=radius-fade){
            return opacity;
        }
        return opacity*(radius-d) /fade;
    }
}