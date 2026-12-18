import java.util.ArrayList;
import java.util.List;

/** Renders a simple line chart in plain text. */
public final class AsciiChart {
    private AsciiChart() {}

    public static String render(List<Double> data, int width, int height) {
        if (data.isEmpty()) return "(no data)";
        List<Double> pts = downsample(data, width);
        double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (double v : pts) { min = Math.min(min, v); max = Math.max(max, v); }
        if (max - min < 1e-9) { // flat series: centre the line on a symmetric axis
            double mid = min;
            min = mid - 1;
            max = mid + 1;
        }

        char[][] grid = new char[height][pts.size()];
        for (char[] row : grid) java.util.Arrays.fill(row, ' ');
        for (int x = 0; x < pts.size(); x++) {
            int level = (int) Math.round((pts.get(x) - min) / (max - min) * (height - 1));
            grid[height - 1 - level][x] = '*';
        }

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < height; r++) {
            double label = max - r * (max - min) / (height - 1);
            sb.append(String.format("%10.2f |", label)).append(new String(grid[r])).append('\n');
        }
        sb.append(" ".repeat(11)).append('+').append("-".repeat(pts.size())).append('\n');
        return sb.toString();
    }

    private static List<Double> downsample(List<Double> data, int width) {
        if (data.size() <= width) return new ArrayList<>(data);
        List<Double> out = new ArrayList<>(width);
        for (int i = 0; i < width; i++) {
            out.add(data.get((int) Math.round(i * (data.size() - 1.0) / (width - 1))));
        }
        return out;
    }
}
