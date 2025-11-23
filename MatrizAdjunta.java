import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class MatrizAdjunta {

    public static void main(String[] args) {
        Path archivoEntrada = Paths.get("input.txt");
        Path archivoSalida = Paths.get("output.txt");

        try {
            
            double[][] matriz = leerMatriz(archivoEntrada);
            
            StringBuilder reporte = new StringBuilder();
            reporte.append("--- MATRIZ ORIGINAL ---\n");
            reporte.append(matrizToString(matriz)).append("\n");

            if (matriz.length != matriz[0].length) {
                throw new Exception("La matriz debe ser cuadrada para calcular su Adjunta.");
            }

            double[][] adjunta = calcularAdjunta(matriz);
            
            reporte.append("--- MATRIZ ADJUNTA ---\n");
            reporte.append("(Transpuesta de la matriz de cofactores)\n");
            reporte.append(matrizToString(adjunta));

            Files.write(archivoSalida, reporte.toString().getBytes());
            System.out.println("¡Cálculo completado! Revisa 'output.txt'");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static double[][] calcularAdjunta(double[][] matriz) {
        int n = matriz.length;
        double[][] adjunta = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // 1. Calcular el signo (+ - + -)
                int signo = ((i + j) % 2 == 0) ? 1 : -1;
                

                double[][] subMatriz = crearSubMatriz(matriz, i, j);

                double detMenor = determinante(subMatriz);

                adjunta[j][i] = signo * detMenor;
            }
        }
        return adjunta;
    }

    public static double determinante(double[][] matriz) {
        int n = matriz.length;
        if (n == 1) return matriz[0][0];
        if (n == 2) return (matriz[0][0] * matriz[1][1]) - (matriz[0][1] * matriz[1][0]);

        double det = 0;
        for (int j = 0; j < n; j++) {
            double[][] subMatriz = crearSubMatriz(matriz, 0, j);
            int signo = (j % 2 == 0) ? 1 : -1;
            det += signo * matriz[0][j] * determinante(subMatriz);
        }
        return det;
    }

    public static double[][] crearSubMatriz(double[][] matriz, int filaExcluida, int colExcluida) {
        int n = matriz.length;
        double[][] nuevaMatriz = new double[n - 1][n - 1];
        int r = -1;
        for (int i = 0; i < n; i++) {
            if (i == filaExcluida) continue;
            r++;
            int c = -1;
            for (int j = 0; j < n; j++) {
                if (j == colExcluida) continue;
                nuevaMatriz[r][++c] = matriz[i][j];
            }
        }
        return nuevaMatriz;
    }

    public static double[][] leerMatriz(Path archivo) throws IOException {
        List<String> lineas = Files.readAllLines(archivo);
        int filas = lineas.size();
        int cols = lineas.get(0).split(",").length;
        double[][] matriz = new double[filas][cols];
        
        for (int i = 0; i < filas; i++) {
            String[] valores = lineas.get(i).split(",");
            for (int j = 0; j < cols; j++) {
                matriz[i][j] = Double.parseDouble(valores[j].trim());
            }
        }
        return matriz;
    }

    public static String matrizToString(double[][] matriz) {
        StringBuilder sb = new StringBuilder();
        for (double[] fila : matriz) {
            sb.append("[ ");
            for (double valor : fila) {
                // Sin decimales si es entero (opcional, se ve mejor)
                if(valor == (long) valor)
                    sb.append(String.format("%d", (long)valor)).append(" ");
                else
                    sb.append(String.format("%.2f", valor)).append(" ");
            }
            sb.append("]\n");
        }
        return sb.toString();
    }
}