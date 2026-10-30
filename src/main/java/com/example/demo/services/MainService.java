package com.example.demo.services;

import org.springframework.stereotype.Service;

@Service()
public class MainService 
{
	public String sayHello(String name)
	{
		return "<h3>Hello "+name+" </br>Welcome to Solom Services</h3>";
	}
}
