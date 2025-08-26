import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        // 世界种子
        long worldSeed = Long.parseLong(args[0]);
        // 搜索范围
        int lux = -512, luy = -512, rdx = 512, rdy = 512;
        // 输出结果数量
        int output_num = 10;

        int len = 17;
        Area area = new Area(new Coordinate(lux, luy), new Coordinate(rdx, rdy));
        area.ChunksSet(worldSeed);

        int xn = area.XL - len, yn = area.YL - len;
        List<SubAreaResult> allResults = new ArrayList<>();

        Area sub_area = new Area(new Coordinate(0, 0), len, len);
        for (int i = 0; i != xn; ++i) {
            for (int j = 0; j != yn; ++j) {
                sub_area.trans(new Coordinate(area.LU.X + i, area.LU.Y + j));
                sub_area.copy(area);
                for (int l = 0; l != Weight.weight.length; ++l) {
                    double size = sub_area.size_cal()[l];
                    allResults.add(new SubAreaResult(sub_area.LU, size, l));
                }
            }
        }
        allResults.sort((a, b) -> Double.compare(b.size, a.size));
        for (int i = 0; i != output_num; ++i) {
            System.out.printf("面积估计：\t%f\t球心位置类型：\t%d\t起始位置：(%d, %d)\n", allResults.get(i).size, allResults.get(i).idx, allResults.get(i).lu.X, allResults.get(i).lu.Y);
        }
    }
}

class Coordinate {
    int X, Y;

    Coordinate(int x, int y) {
        X = x;
        Y = y;
    }
}

class SubAreaResult {
    Coordinate lu;
    double size;
    int idx;

    SubAreaResult(Coordinate lu, double size, int idx) {
        this.lu = lu;
        this.size = size;
        this.idx = idx;
    }
}

class Area {
    Coordinate LU, RD;
    double[][] array;
    int XL, YL;

    Area(Coordinate left_up, Coordinate right_down) {
        if (right_down.Y <= left_up.Y || right_down.X <= left_up.X) {
            throw new IllegalArgumentException("右下角坐标应大于左上");
        }
        LU = left_up;
        RD = right_down;
        XL = RD.X - LU.X;
        YL = RD.Y - LU.Y;
        array = new double[XL][YL];
    }

    Area(Coordinate left_up, int xl, int yl) {
        if (xl <= 0 || yl <= 0) {
            throw new IllegalArgumentException("区域大小应大于0");
        }
        XL = xl;
        YL = yl;
        LU = left_up;
        RD = new Coordinate(LU.X + XL, LU.Y + YL);
        array = new double[XL][YL];
    }

    void ChunksSet(long worldSeed) {
        for (int i = 0; i != XL; ++i) {
            for (int j = 0; j != YL; ++j) {
                int absX = LU.X + i;
                int absY = LU.Y + j;
                array[i][j] = isSlimeChunk(worldSeed, absX, absY) ? 1 : 0;
            }
        }
    }

    boolean isSlimeChunk(long worldSeed,     // 世界种子，一个64位整数，可以通过/seed获取
                         int chunkX,        // 区块X轴坐标，32位整数
                         int chunkZ) {      // 区块Z轴坐标，32位整数
        Random rng = new Random(
                worldSeed +
                        (chunkX * chunkX) * 0x4C1906 +
                        (chunkX * 0x5AC0DB) +
                        (chunkZ * chunkZ) * 0x4307A7L +
                        (chunkZ * 0x5F24F) ^ 0x3AD8025F
        );
        return rng.nextInt(10) == 0;
    }

    void copy(Area area) {
        int baseX = this.LU.X - area.LU.X;
        int baseY = this.LU.Y - area.LU.Y;
        for (int i = 0; i != XL; ++i) {
            if (YL >= 0) {
                System.arraycopy(area.array[baseX + i], baseY, array[i], 0, YL);
            }
        }
    }

    void trans(Coordinate aim) {
        LU = aim;
        RD.X = aim.X + XL;
        RD.Y = aim.Y + YL;
    }

    double[] size_cal() {
        double[] size = new double[Weight.weight.length];
        for (int l = 0; l != Weight.weight.length; ++l) {
            for (int i = 0; i != XL; ++i) {
                for (int j = 0; j != YL; ++j) {
                    size[l] += array[i][j] * Weight.weight[l][i][j];
                }
            }
        }
        return size;
    }
}

class Weight {
    public static final double[][][] weight = {
            {
                    {0, 0, 0, 0, 0, 0.009810, 0.225599, 0.421975, 0.488019, 0.424313, 0.229982, 0.011296, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0.007182, 0.405343, 0.883109, 1, 1, 1, 1, 1, 0.888662, 0.415111, 0.008905, 0, 0, 0},
                    {0, 0, 0.043953, 0.711577, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.723355, 0.049124, 0, 0},
                    {0, 0.007182, 0.711577, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.725941, 0.009767, 0},
                    {0, 0.405343, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.422292, 0},
                    {0.009810, 0.883109, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.895675, 0.014027},
                    {0.225599, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.238725},
                    {0.421975, 1, 1, 1, 1, 1, 1, 0.476587, 0.041942, 0.461362, 1, 1, 1, 1, 1, 1, 0.431772},
                    {0.488019, 1, 1, 1, 1, 1, 1, 0.041942, 0, 0.024993, 1, 1, 1, 1, 1, 1, 0.496696},
                    {0.424313, 1, 1, 1, 1, 1, 1, 0.461362, 0.024993, 0.445849, 1, 1, 1, 1, 1, 1, 0.434071},
                    {0.229982, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.243034},
                    {0.011296, 0.888662, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.900935, 0.015780},
                    {0, 0.415111, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.432060, 0},
                    {0, 0.008905, 0.723355, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.737432, 0.011778, 0},
                    {0, 0, 0.049124, 0.725941, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.737432, 0.054582, 0, 0},
                    {0, 0, 0, 0.009767, 0.422292, 0.895675, 1, 1, 1, 1, 1, 0.900935, 0.432060, 0.011778, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0.014027, 0.238725, 0.431772, 0.496696, 0.434071, 0.243034, 0.015780, 0, 0, 0, 0, 0}
            },
            {
                    {0, 0, 0, 0, 0.181004, 0.586368, 0.849206, 0.978668, 0.980031, 0.854058, 0.593958, 0.190687, 0, 0, 0, 0, 0},
                    {0, 0, 0.030210, 0.586108, 0.993088, 1, 1, 1, 1, 1, 1, 0.995578, 0.602407, 0.034339, 0, 0, 0},
                    {0, 0.030210, 0.740993, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.760113, 0.038549, 0, 0},
                    {0, 0.586108, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.608551, 0, 0},
                    {0.181004, 0.993088, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.995465, 0.191736, 0},
                    {0.586368, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.592934, 0},
                    {0.849206, 1, 1, 1, 1, 1, 0.994709, 0.634665, 0.626606, 0.992832, 1, 1, 1, 1, 1, 0.851600, 0},
                    {0.978668, 1, 1, 1, 1, 1, 0.634665, 0, 0, 0.612643, 1, 1, 1, 1, 1, 0.979007, 0},
                    {0.980031, 1, 1, 1, 1, 1, 0.626606, 0, 0, 0.604455, 1, 1, 1, 1, 1, 0.980348, 0},
                    {0.854058, 1, 1, 1, 1, 1, 0.992832, 0.612643, 0.604455, 0.990635, 1, 1, 1, 1, 1, 0.856375, 0},
                    {0.593958, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.600403, 0},
                    {0.190687, 0.995578, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.997440, 0.201741, 0},
                    {0, 0.602407, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.624591, 0, 0},
                    {0, 0.034339, 0.760113, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.778876, 0.043267, 0, 0},
                    {0, 0, 0.038549, 0.608551, 0.995465, 1, 1, 1, 1, 1, 1, 0.997440, 0.624591, 0.043267, 0, 0, 0},
                    {0, 0, 0, 0, 0.191736, 0.592934, 0.851600, 0.979007, 0.980348, 0.856375, 0.600403, 0.201741, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}

            },
            {
                    {0, 0, 0, 0, 0.071173, 0.435224, 0.703277, 0.835068, 0.836406, 0.708117, 0.443164, 0.076483, 0, 0, 0, 0, 0},
                    {0, 0, 0.000768, 0.411811, 0.943164, 1, 1, 1, 1, 1, 1, 0.950312, 0.428315, 0.001561, 0, 0, 0},
                    {0, 0.000768, 0.572940, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.596006, 0.003023, 0, 0},
                    {0, 0.411811, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.437020, 0, 0},
                    {0.071173, 0.943164, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.951121, 0.078861, 0},
                    {0.435224, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.444188, 0},
                    {0.703277, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.707987, 0},
                    {0.835068, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.837686, 0},
                    {0.836406, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.839002, 0},
                    {0.708117, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.712750, 0},
                    {0.443164, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.452003, 0},
                    {0.076483, 0.950312, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.957757, 0.084485, 0},
                    {0, 0.428315, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.453263, 0, 0},
                    {0, 0.001561, 0.596006, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0.618887, 0.004352, 0, 0},
                    {0, 0, 0.003023, 0.437020, 0.951121, 1, 1, 1, 1, 1, 1, 0.957757, 0.453263, 0.004352, 0, 0, 0},
                    {0, 0, 0, 0, 0.078861, 0.444188, 0.707987, 0.837686, 0.839002, 0.712750, 0.452003, 0.084485, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
            }
    };
}
