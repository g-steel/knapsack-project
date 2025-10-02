# CSC 310 Project 2

## Description
This project will compare two different versions of the knapsack problem: recursively (DP with memory) and non-recursively (DP).
By tracking the execution time over the course of 30 different instance for small, medium, and large problems, 
you will be able to see the differences in these two implementations. 

## Inputs
There is no initial input before running the program.

When running the program it will prompt the user to enter in a value, while will correspond to what size problem you want 
it to solve (1 = small, 2 = medium, 3 = large). The program will then create 30 random instances of different values and size in one file. 

There are no Makefiles.

## Outputs
When the program is run correctly the output will show each numbered instance with the optimal value and the runtime in ms. 
It will show both the recursive and non-recursive back to back with labels to make it clear.

## Conclusions
Overall as the number of items and W get significantly large it will be more time efficient to use DP with memory.
