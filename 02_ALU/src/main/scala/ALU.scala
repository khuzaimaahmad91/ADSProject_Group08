// ADS I Class Project
// Assignment 02: Arithmetic Logic Unit and UVM Testbench
//
// Chair of Electronic Design Automation, RPTU University Kaiserslautern-Landau
// File created on 09/21/2025 by Tharindu Samarakoon (gug75kex@rptu.de)
// File updated on 10/29/2025 by Tobias Jauch (tobias.jauch@rptu.de)

package Assignment02

import chisel3._
import chisel3.util._
import chisel3.experimental.ChiselEnum

//ToDo: define AluOp Enum
object ALUOp extends ChiselEnum {
  val ADD, SUB, AND, OR, XOR, SLL, SRL, SRA, SLT, SLTU, PASSB = Value
}

class ALU extends Module {
  
  val io = IO(new Bundle {
    //ToDo: define IOs
    val operandA = Input(UInt(32.W)) // Input of operandA of 32-bit wide
    val operandB = Input(UInt(32.W)) // Input of operandB of 32-bit wide
    val operation = Input(ALUOp())
    val aluResult = Output(UInt(32.W)) // Output of the operation: 32-bit wide
  })

  // Default output assignment
    io.aluResult := 0.U

 // Shift amount: the number of positions to shift
 val shamt = io.operandB(4, 0) // extracts the five least significant bits of operand B

  //ToDo: implement ALU functionality according to the task specification
    switch(io.operation){
      is(ALUOp.ADD) { // ADD operation
        io.aluResult := io.operandA + io.operandB
      }
      is(ALUOp.SUB) { // SUB operation
        io.aluResult := io.operandA - io.operandB
      }
      is(ALUOp.AND){  // AND bitwise operation
        io.aluResult := io.operandA & io.operandB
      }
      is(ALUOp.OR){ // OR bitwise operation
        io.aluResult := io.operandA | io.operandB
      }
      is(ALUOp.XOR){ // XOR bitwise operation
        io.aluResult := io.operandA ^ io.operandB
      }
      is(ALUOp.SLL) { // SLL (Shift Left Logical) Operation
        io.aluResult := io.operandA << shamt
      }
      is(ALUOp.SRL) { // SRL (Shift Right Logical) operation
        io.aluResult := io.operandA >> shamt
      }
      is(ALUOp.SRA) { // SRA (Shift Right Arithmetic) operation
        io.aluResult := (io.operandA.asSInt >> shamt).asUInt //
      }
      is(ALUOp.PASSB){ //PASSB operation
        io.aluResult := io.operandB
      }
      is(ALUOp.SLTU) { // less than (unsigned)
        io.aluResult := (io.operandA < io.operandB).asUInt
      }
      is(ALUOp.SLT) { //less than (signed)
        //convert the operands to singed integer and then compare
        io.aluResult := (io.operandA.asSInt < io.operandB.asSInt).asUInt
      }
    }
}
