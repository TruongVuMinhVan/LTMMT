package bai05.bai05_bt02;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Server_BT02 {
    private static final int PORT = 12346;

    public static void main(String[] args) {

        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Server tinh toan dang chay tren cong %d\n", PORT);
            System.out.printf("Dang cho client ket noi...\n");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.printf("Client da ket noi: %s\n",
                        clientSocket.getInetAddress().toString());

                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.printf("Loi server: %s\n", e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String expression;

            while ((expression = in.readLine()) != null) {
                System.out.printf("Nhan bieu thuc: %s\n", expression);

                try {
                    double result = evaluateExpression(expression);
                    String resultStr = "Ket qua: " + result;
                    out.println(resultStr);
                    System.out.println(resultStr);
                } catch (Exception e) {
                    String error = "Loi: " + e.getMessage();
                    out.println(error);
                    System.out.println(error);
                }
            }

        } catch (IOException e) {
            System.err.printf("Loi xu ly client: %s\n", e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.println("Da dong ket noi client");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static double evaluateExpression(String expr) throws Exception {
        expr = expr.replaceAll("\\s+", ""); 

        if (expr.isEmpty()) {
            throw new Exception("Bieu thuc rong");
        }

        List<String> postfix = toPostfix(expr);
        return evalPostfix(postfix);
    }

    private static List<String> toPostfix(String expr) throws Exception {
        List<String> output = new ArrayList<>();
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder number = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    number.append(expr.charAt(i));
                    i++;
                }
                i--;
                output.add(number.toString());
            }
            else if (c == '-' && (i == 0 || expr.charAt(i - 1) == '(')) {
                // âm → coi như 0 - x
                output.add("0");
                ops.push('-');
            }
            else if (c == '(') {
                ops.push(c);
            }
            else if (c == ')') {
                while (!ops.isEmpty() && ops.peek() != '(') {
                    output.add(String.valueOf(ops.pop()));
                }
                if (ops.isEmpty()) {
                    throw new Exception("Ngoac khong hop le");
                }
                ops.pop(); 
            }
            else if (isOperator(c)) {
                while (!ops.isEmpty() && precedence(ops.peek()) >= precedence(c)) {
                    output.add(String.valueOf(ops.pop()));
                }
                ops.push(c);
            }
            else {
                throw new Exception("Ky tu khong hop le: " + c);
            }
        }

        while (!ops.isEmpty()) {
            char op = ops.pop();
            if (op == '(' || op == ')') {
                throw new Exception("Ngoac khong hop le");
            }
            output.add(String.valueOf(op));
        }

        return output;
    }

    
    private static double evalPostfix(List<String> postfix) throws Exception {
        Stack<Double> st = new Stack<>();

        for (String token : postfix) {
            if (isNumber(token)) {
                st.push(Double.parseDouble(token));
            } else if (token.length() == 1 && isOperator(token.charAt(0))) {
                double b = st.pop();
                double a = st.pop();

                switch (token.charAt(0)) {
                    case '+': st.push(a + b); break;
                    case '-': st.push(a - b); break;
                    case '*': st.push(a * b); break;
                    case '/':
                        if (b == 0) throw new Exception("Khong the chia cho 0");
                        st.push(a / b);
                        break;
                }
            } else {
                throw new Exception("Token khong hop le: " + token);
            }
        }

        if (st.size() != 1) {
            throw new Exception("Bieu thuc sai");
        }

        return st.pop();
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private static int precedence(char c) {
        return switch (c) {
            case '+', '-' -> 1;
            case '*', '/' -> 2;
            default -> -1;
        };
    }

    private static boolean isNumber(String s) {
        return s.matches("-?\\d+(\\.\\d+)?");
    }
}
