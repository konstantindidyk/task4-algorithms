package com.banksim;


import com.banksim.di.AppContainer;
import com.banksim.ports.BankService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AppContainer container = new AppContainer();
        BankService bank = container.bankService();

        try (Scanner sc = new Scanner(System.in)) {
            boolean running = true;

            System.out.println("=== СИМУЛЯЦІЯ РОБОТИ БАНКУ (DI + SOLID) ===");

            while (running) {
                System.out.println("""
                        
                        МЕНЮ:
                        1) Створити клієнта
                        2) Відкрити рахунок клієнту
                        3) Поповнити рахунок
                        4) Зняти кошти з рахунку
                        5) Переказ між рахунками
                        6) Відкрити депозит
                        7) Нарахувати відсотки за депозитами (крок симуляції)
                        8) Подати заявку на кредит
                        9) Здійснити щомісячний платіж по кредиту
                        10) Оновити валютні курси (випадково)
                        11) Переглянути інформацію про клієнта
                        0) Вийти
                        """);

                System.out.print("Ваш вибір: ");
                String choice = sc.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> {
                            System.out.print("Імʼя клієнта: ");
                            String name = sc.nextLine().trim();
                            System.out.print("Кредитний рейтинг (0..100): ");
                            int risk = Integer.parseInt(sc.nextLine().trim());
                            String clientId = bank.createClient(name, risk);
                            System.out.println("Клієнта створено. ID = " + clientId);
                        }
                        case "2" -> {
                            System.out.print("ID клієнта: ");
                            String clientId = sc.nextLine().trim();
                            System.out.print("Валюта рахунку (UAH / USD / EUR): ");
                            String currency = sc.nextLine().trim().toUpperCase();
                            String accountId = bank.openAccount(clientId, currency);
                            System.out.println("Рахунок відкрито. ID = " + accountId);
                        }
                        case "3" -> {
                            System.out.print("ID рахунку: ");
                            String accId = sc.nextLine().trim();
                            System.out.print("Сума поповнення: ");
                            long amount = Long.parseLong(sc.nextLine().trim());
                            bank.deposit(accId, amount);
                            System.out.println("Рахунок успішно поповнено.");
                        }
                        case "4" -> {
                            System.out.print("ID рахунку: ");
                            String accId = sc.nextLine().trim();
                            System.out.print("Сума зняття: ");
                            long amount = Long.parseLong(sc.nextLine().trim());
                            bank.withdraw(accId, amount);
                            System.out.println("Кошти знято з рахунку.");
                        }
                        case "5" -> {
                            System.out.print("ID рахунку відправника: ");
                            String from = sc.nextLine().trim();
                            System.out.print("ID рахунку отримувача: ");
                            String to = sc.nextLine().trim();
                            System.out.print("Сума переказу: ");
                            long amount = Long.parseLong(sc.nextLine().trim());
                            bank.transfer(from, to, amount);
                            System.out.println("Переказ виконано успішно.");
                        }
                        case "6" -> {
                            System.out.print("ID рахунку для депозиту: ");
                            String accId = sc.nextLine().trim();
                            System.out.print("Сума депозиту: ");
                            long amount = Long.parseLong(sc.nextLine().trim());
                            System.out.print("Термін (у днях, напр. 30 / 90 / 180): ");
                            int days = Integer.parseInt(sc.nextLine().trim());
                            String depId = bank.openDeposit(accId, amount, days);
                            System.out.println("Депозит відкрито. ID = " + depId);
                        }
                        case "7" -> {
                            bank.accrueDeposits();
                            System.out.println("Відсотки за депозитами нараховано.");
                        }
                        case "8" -> {
                            System.out.print("ID клієнта: ");
                            String clientId = sc.nextLine().trim();
                            System.out.print("Сума кредиту: ");
                            long amount = Long.parseLong(sc.nextLine().trim());
                            System.out.print("Термін кредиту (у місяцях): ");
                            int months = Integer.parseInt(sc.nextLine().trim());
                            String loanId = bank.requestLoan(clientId, amount, months);
                            System.out.println("Результат заявки: " + loanId);
                        }
                        case "9" -> {
                            System.out.print("ID кредиту: ");
                            String loanId = sc.nextLine().trim();
                            bank.payLoanMonthly(loanId);
                            System.out.println("Щомісячний платіж по кредиту виконано.");
                        }
                        case "10" -> {
                            bank.updateExchangeRates();
                            System.out.println("Валютні курси оновлено.");
                        }
                        case "11" -> {
                            System.out.print("ID клієнта: ");
                            String clientId = sc.nextLine().trim();
                            System.out.println(bank.clientSummary(clientId));
                        }
                        case "0" -> {
                            running = false;
                            System.out.println("Роботу завершено. До побачення!");
                        }
                        default -> System.out.println("Невірний пункт меню. Спробуйте ще раз.");
                    }
                } catch (Exception ex) {
                    System.out.println("ПОМИЛКА: " + ex.getMessage());
                }
            }
        }
    }
}