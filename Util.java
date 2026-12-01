public class Util{
    public static void writeSaveMap(double[][] map, String fileName)
    {
        int width = map.length;
        int height = map[0].length;
        Image out = new Image(255, width, height);

        for (int x = 0; x<width; x++){
            for (int y = 0; y<height; y++){ 
                if (map[x][y] < 0){
                    out.pixels[x][y] = 0; //lower bound clipping
                }
                else if (map[x][y] > 255){
                    out.pixels[x][y] = 255;
                }
                else{
                    out.pixels[x][y] = (int)map[x][y];
                }
            }
        }
        out.WritePGM(fileName);
    }

    public static double[][] rescale(double[][] m)
    {
        int width = m.length;
        int height = m[0].length;
        double min = m[0][0];
        double max = m[0][0];
        double[][] resResult = new double[width][height];

        for (int x = 0; x<width; x++){
            for (int y = 0; y<height; y++)
            {
                min = Math.min(min,m[x][y]);
                max= Math.max(max, m[x][y]);
            }
        }

        if (max == min){ //flat map caused div by 0,
                         // just leave result at 0 instead
            return resResult;
        }

        for (int x = 0; x<width; x++){
            for (int y = 0; y<height; y++)
            {
                resResult[x][y] = (m[x][y] - min) * 255 / (max-min);
            }
        }
        return resResult;            
    }
}
