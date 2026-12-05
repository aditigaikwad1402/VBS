package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class TransactionsController {
    @Autowired          //interface ka obj banane ke liye
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;  //interface ka obj banane ke liye
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj)
    {
        User user = userRepo.findById(obj.getId())       //ye wala clear hai from previous Postmapping("/") iin usercontroller
                .orElseThrow(()->new RuntimeException("User not found"));
        double newBalance = obj.getAmount() + user.getBalance();          //adding current balance and amount
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t =new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs."+obj.getAmount()+"Deposited successfully");
        t.setUserId(user.getId());
        transactionsRepo.save(t);

return "Deposited Successfully";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj)
    {
        User user = userRepo.findById(obj.getId())       //ye wala clear hai from previous Postmapping("/") iin usercontroller
                .orElseThrow(()->new RuntimeException("User not found"));

        double newBalance = user.getBalance() - obj.getAmount();  //subtracting current balance and amount
        if(newBalance<0)
            return "Insufficient balance";
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t =new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs."+obj.getAmount()+"Withdrawal successfully");
        t.setUserId(user.getId());
        transactionsRepo.save(t);

        return "Withdrawal Successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)   //array of object that is array of transactions table is passed
    {
        return transactionsRepo.findAllByUserId(id);
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec==null)
            return "Recipient not found";
        if(obj.getAmount()<1)
            return "Invalid Amount";
        if(sender.getId()== rec.getId())
            return "Self Transfer Not Allowed";
        double sbalance = sender.getBalance() - obj.getAmount();
        if(sbalance<0)
            return  "Insufficient Balance";
        sender.setBalance(sbalance);
        double rbalance = rec.getBalance() + obj.getAmount();
        rec.setBalance(rbalance);

        userRepo.save(sender);
        userRepo.save(rec);

        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setUserId(sender.getId());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs "+obj.getAmount()+" Sent to "+rec.getUsername());
        t1.setAmount(obj.getAmount());

        t2.setUserId(rec.getId());
        t2.setCurrBalance(rbalance);
        t2.setDescription("Rs "+obj.getAmount()+" Received From "+sender.getUsername());
        t2.setAmount(obj.getAmount());

        transactionsRepo.save(t1);
        transactionsRepo.save(t2);
        return "Transfer Completed Successfully";
    }

}
