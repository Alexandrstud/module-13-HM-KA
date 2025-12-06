package m13;

public class TicketMachineDemo {

    public static void main(String[] args) {
        TicketVendingMachine machine = new TicketVendingMachine(5);

        machine.selectTicket(200);
        machine.insertMoney(100);
        machine.insertMoney(100);
        machine.dispenseTicket();

        machine.selectTicket(300);
        machine.insertMoney(100);
        machine.cancel();

        machine.selectTicket(150);
        machine.insertMoney(200);
        machine.cancel();
    }

    interface TicketMachineState {
        void selectTicket(int price);
        void insertMoney(int amount);
        void cancel();
        void dispenseTicket();
    }

    static class TicketVendingMachine {

        private final TicketMachineState idleState;
        private final TicketMachineState waitingForMoneyState;
        private final TicketMachineState moneyReceivedState;
        private final TicketMachineState ticketDispensedState;
        private final TicketMachineState transactionCanceledState;

        private TicketMachineState currentState;

        private int balance = 0;
        private int ticketPrice = 0;
        private int ticketsInStock;

        public TicketVendingMachine(int tickets) {
            this.ticketsInStock = tickets;

            idleState = new IdleState();
            waitingForMoneyState = new WaitingForMoneyState();
            moneyReceivedState = new MoneyReceivedState();
            ticketDispensedState = new TicketDispensedState();
            transactionCanceledState = new TransactionCanceledState();

            currentState = idleState;
        }

        public void selectTicket(int price) {
            currentState.selectTicket(price);
        }

        public void insertMoney(int amount) {
            currentState.insertMoney(amount);
        }

        public void cancel() {
            currentState.cancel();
        }

        public void dispenseTicket() {
            currentState.dispenseTicket();
        }

        void setState(TicketMachineState state) {
            this.currentState = state;
        }

        TicketMachineState getIdleState() {
            return idleState;
        }

        TicketMachineState getWaitingForMoneyState() {
            return waitingForMoneyState;
        }

        TicketMachineState getMoneyReceivedState() {
            return moneyReceivedState;
        }

        TicketMachineState getTicketDispensedState() {
            return ticketDispensedState;
        }

        TicketMachineState getTransactionCanceledState() {
            return transactionCanceledState;
        }

        int getBalance() {
            return balance;
        }

        void addToBalance(int amount) {
            balance += amount;
            System.out.println("Баланс: " + balance);
        }

        void resetBalance() {
            balance = 0;
        }

        int getTicketPrice() {
            return ticketPrice;
        }

        void setTicketPrice(int price) {
            this.ticketPrice = price;
        }

        int getTicketsInStock() {
            return ticketsInStock;
        }

        void decrementTicketStock() {
            if (ticketsInStock > 0) ticketsInStock--;
        }

        class IdleState implements TicketMachineState {
            public void selectTicket(int price) {
                if (ticketsInStock <= 0) {
                    System.out.println("Билеты закончились.");
                    return;
                }
                setTicketPrice(price);
                System.out.println("Выбран билет: " + price);
                setState(waitingForMoneyState);
            }
            public void insertMoney(int amount) {
                System.out.println("Сначала выберите билет.");
            }
            public void cancel() {
                System.out.println("Нет активной транзакции.");
            }
            public void dispenseTicket() {
                System.out.println("Покупка не начата.");
            }
        }

        class WaitingForMoneyState implements TicketMachineState {
            public void selectTicket(int price) {
                System.out.println("Билет уже выбран. Отмените транзакцию.");
            }
            public void insertMoney(int amount) {
                addToBalance(amount);
                if (balance >= ticketPrice) {
                    System.out.println("Средств достаточно.");
                    setState(moneyReceivedState);
                } else {
                    System.out.println("Не хватает: " + (ticketPrice - balance));
                }
            }
            public void cancel() {
                System.out.println("Транзакция отменена.");
                if (balance > 0) {
                    System.out.println("Возврат: " + balance);
                    resetBalance();
                }
                setState(transactionCanceledState);
            }
            public void dispenseTicket() {
                System.out.println("Недостаточно денег.");
            }
        }

        class MoneyReceivedState implements TicketMachineState {
            public void selectTicket(int price) {
                System.out.println("Оплата уже внесена.");
            }
            public void insertMoney(int amount) {
                System.out.println("Средств уже достаточно.");
            }
            public void cancel() {
                System.out.println("Транзакция отменена. Возврат: " + balance);
                resetBalance();
                setState(transactionCanceledState);
            }
            public void dispenseTicket() {
                if (ticketsInStock <= 0) {
                    System.out.println("Нет билетов. Возврат: " + balance);
                    resetBalance();
                    setState(transactionCanceledState);
                    return;
                }
                decrementTicketStock();
                int change = balance - ticketPrice;
                resetBalance();
                System.out.println("Билет выдан. Осталось билетов: " + ticketsInStock);
                if (change > 0) System.out.println("Сдача: " + change);
                setState(ticketDispensedState);
            }
        }

        class TicketDispensedState implements TicketMachineState {
            public void selectTicket(int price) {
                System.out.println("Операция завершена. Начните новую покупку.");
                setState(idleState);
            }

            public void insertMoney(int amount) {
                System.out.println("Покупка завершена. Нельзя вносить деньги.");
            }

            public void cancel() {
                System.out.println("Нечего отменять. Покупка завершена.");
            }

            public void dispenseTicket() {
                System.out.println("Билет уже выдан.");
                setState(idleState);
            }
        }


        class TransactionCanceledState implements TicketMachineState {
            public void selectTicket(int price) {
                System.out.println("Транзакция отменена. Новая покупка.");
                setState(idleState);
                selectTicket(price);
            }
            public void insertMoney(int amount) {
                System.out.println("Сначала выберите билет.");
            }
            public void cancel() {
                System.out.println("Уже отменено.");
                setState(idleState);
            }
            public void dispenseTicket() {
                System.out.println("Транзакция отменена.");
            }
        }
    }
}
