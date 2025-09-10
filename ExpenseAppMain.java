package Practical;

class Employee {
    private int empId;
    private String name;
    private String dept;
    private String email;

    public Employee(int empId, String name, String dept, String email) {
        this.empId = empId;
        this.name = name;
        this.dept = dept;
        this.email = email;
    }

    public int getEmpId() {
        return empId;
    }

    public String getName() {
        return name;
    }

    public String getDept() {
        return dept;
    }

    public String getEmail() {
        return email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "Employee[ID=" + empId + ", Name=" + name + ", Dept=" + dept + "]";
    }
}

class Manager extends Employee {
    private double approvalLimit;

    public Manager(int empId, String name, String dept, String email, double approvalLimit) {
        super(empId, name, dept, email);
        this.approvalLimit = approvalLimit;
    }

    public double getApprovalLimit() {
        return approvalLimit;
    }

    public boolean approve(Expense exp) {
        if (exp.getAmount() <= approvalLimit) {
            exp.setStatus("APPROVED");
            return true;
        } else {
            exp.setStatus("REJECTED");
            return false;
        }
    }
}

class Expense {
    private int expenseId;
    private String type; // Travel / Meals etc.
    private double amount;
    private String status;
    private Employee requester;

    public Expense(int expenseId, String type, double amount, Employee requester) {
        this.expenseId = expenseId;
        this.type = type;
        this.amount = amount;
        this.requester = requester;
        this.status = "SUBMITTED";
    }

    public void submit() {
        this.status = "SUBMITTED";
    }

    public void submit(String costCenter) {
        this.status = "SUBMITTED (CostCenter: " + costCenter + ")";
    }

    public int getExpenseId() {
        return expenseId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public Employee getRequester() {
        return requester;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Expense[ID=" + expenseId + ", Type=" + type + ", Amount=" + amount +
                ", Status=" + status + ", Requester=" + requester.getName() + "]";
    }
}

class ExpenseService {
    private Expense[] expenses;
    private int count;

    public ExpenseService(int size) {
        expenses = new Expense[size];
        count = 0;
    }

    public void submission(Expense exp) {
        if (count < expenses.length) {
            expenses[count++] = exp;
            System.out.println("Expense submitted: " + exp);
        } else {
            System.out.println("Cannot add more expenses. Limit reached.");
        }
    }

    public void approval(Manager mgr, Expense exp) {
        boolean result = mgr.approve(exp);
        System.out.println("Manager " + mgr.getName() + " approval: " +
                (result ? "APPROVED" : "REJECTED"));
    }

    public void reimbursement(Expense exp) {
        if ("APPROVED".equals(exp.getStatus())) {
            exp.setStatus("REIMBURSED");
            System.out.println("Expense reimbursed: " + exp);
        } else {
            System.out.println("Expense cannot be reimbursed (Not Approved): " + exp);
        }
    }

    public void listByStatus(String status) {
        System.out.println("\nExpenses with status: " + status);
        for (int i = 0; i < count; i++) {
            if (expenses[i].getStatus().contains(status)) {
                System.out.println(expenses[i]);
            }
        }
    }

    public double calculateTotal(Employee emp) {
        double total = 0;
        for (int i = 0; i < count; i++) {
            if (expenses[i].getRequester().equals(emp) &&
                    expenses[i].getStatus().equals("REIMBURSED")) {
                total += expenses[i].getAmount();
            }
        }
        return total;
    }
}

public class ExpenseAppMain {
    public static void main(String[] args) {
        Employee e1 = new Employee(309, "Deva", "IT", "Deva@company.com");
        Employee e2 = new Employee(306, "Ravi", "Finance", "Ravi@company.com");
        Manager m1 = new Manager(310, "Ayisha", "IT", "ayisha@company.com", 5000);

        ExpenseService service = new ExpenseService(10);

        Expense ex1 = new Expense(1, "Travel", 3000, e1);
        Expense ex2 = new Expense(2, "Meals", 6000, e2);

        ex1.submit();
        ex2.submit("CC-101");

        service.submission(ex1);
        service.submission(ex2);

        service.approval(m1, ex1);
        service.approval(m1, ex2);

        service.reimbursement(ex1);
        service.reimbursement(ex2);

        service.listByStatus("APPROVED");
        service.listByStatus("REJECTED");
        service.listByStatus("REIMBURSED");

        System.out.println("\nTotal reimbursed for " + e1.getName() + ": " + service.calculateTotal(e1));
        System.out.println("Total reimbursed for " + e2.getName() + ": " + service.calculateTotal(e2));
    }
}
