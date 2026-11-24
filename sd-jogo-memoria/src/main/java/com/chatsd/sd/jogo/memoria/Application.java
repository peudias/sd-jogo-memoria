
package com.chatsd.sd.jogo.memoria;

import com.chatsd.sd.jogo.memoria.Enums.EnumResultadoJogada;
import com.chatsd.sd.jogo.memoria.Models.Tabuleiro;
import com.chatsd.sd.jogo.memoria.Services.ServiceTabuleiro;

import java.util.Scanner;

public class Application {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        Tabuleiro tabuleiro = new Tabuleiro(4);

        ServiceTabuleiro serviceTabuleiro =
                new ServiceTabuleiro(tabuleiro);

        int jogadas = 0;

        System.out.println("===== JOGO DA MEMÓRIA =====");

        while (!serviceTabuleiro.verificarFimDeJogo()) {

            serviceTabuleiro.toPrint();

            System.out.println("\nPrimeira carta:");

            System.out.print("Linha: ");
            int linha1 = scanner.nextInt();

            System.out.print("Coluna: ");
            int coluna1 = scanner.nextInt();

            System.out.println("\nSegunda carta:");

            System.out.print("Linha: ");
            int linha2 = scanner.nextInt();

            System.out.print("Coluna: ");
            int coluna2 = scanner.nextInt();

            try {

                EnumResultadoJogada resultado =
                        serviceTabuleiro.jogada(
                                linha1, coluna1,
                                linha2, coluna2
                        );

                jogadas++;

                System.out.println("\n===== RESULTADO =====");

                serviceTabuleiro.toPrint();

                if (resultado == EnumResultadoJogada.PAR_ENCONTRADO) {

                    System.out.println("Par encontrado!");

                } else {

                    System.out.println("Você errou! Aguarde...");

                    Thread.sleep(2000);

                    serviceTabuleiro.esconderCartas();
                }

                System.out.println();

            } catch (IllegalArgumentException e) {

                System.out.println("\nErro: " + e.getMessage());

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                System.out.println("Execução interrompida.");
                break;
            }
        }

        System.out.println("===== FIM DE JOGO =====");

        serviceTabuleiro.toPrint();

        System.out.println("\nParabéns! Você encontrou todos os pares.");
        System.out.println("Total de jogadas: " + jogadas);

        scanner.close();
    }
}
