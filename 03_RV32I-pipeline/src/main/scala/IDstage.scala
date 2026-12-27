// ADS I Class Project
// Pipelined RISC-V Core - ID Stage
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/09/2026 by Tobias Jauch (@tojauch)

/*
Instruction Decode (ID) Stage: decoding and operand fetch

Extracted Fields from 32-bit Instruction (see RISC-V specification for reference):
    opcode: instruction format identifier
    funct3: selects variant within instruction format
    funct7: further specifies operation type (R-type only)
    rd: destination register address
    rs1: first source register address
    rs2: second source register address
    imm: 12-bit immediate value (I-type, sign-extended)

Register File Interfaces:
    regFileReq_A, regFileResp_A: read port for rs1 operand
    regFileReq_B, regFileResp_B: read port for rs2 operand

Internal Signals:
    Combinational decoders for instructions

Functionality:
    Decode opcode to determine instruction and identify operation (ADD, SUB, XOR, ...)
    Output: uop (operation code), rd, operandA (from rs1), operandB (rs2 or immediate)

Outputs:
    uop: micro-operation code (identifies instruction type)
    rd: destination register index
    operandA: first operand
    operandB: second operand 
    XcptInvalid: exception flag for invalid instructions
*/

package core_tile

import chisel3._
import chisel3.util._
import uopc._

// -----------------------------------------
// Decode Stage
// -----------------------------------------

//ToDo: Add your implementation according to the specification above here
class ID  extends Module {
  val io = IO(new Bundle {
    //inputs
    val Instr = Input(UInt(32.W))
    //to handle write requestes from the write back stage
    val regFileReq = Input(new regFileWriteReq)
    // Outputs
    val uop = Output(uopc())
    val rd = Output(UInt(5.W))
    val operandA = Output(UInt(32.W))
    val operandB = Output(UInt(32.W))
    val XcptInvalid = Output(Bool())
  })

//ToDo: Add your implementation according to the specification above here
  // Instruction fields - from the RISC-V Instruction Set Manual Volume I file
  //same parts for I-types and R-types 
  val opcode = io.Instr(6, 0)
  val rdAddr = io.Instr(11, 7)
  val funct3 = io.Instr(14, 12)
  val rs1 = io.Instr(19, 15)
  //parts for R-Type only
  val rs2 = io.Instr(24, 20)
  val funct7 = io.Instr(31, 25)
  //parts for I-Type only
  //this to sign extention of the immediate 
  val imm = Cat(Fill(20, io.Instr(31)), io.Instr(31, 20))

  //Register file
  val rf = Module(new regFile)
  rf.io.req_1.addr := rs1      //Address input to determine read register1 
  rf.io.req_2.addr := rs2      //Address inputs to determine read register2
  
  //write request for the write back stage
  rf.io.req_3.addr := io.regFileReq.addr
  rf.io.req_3.data := io.regFileReq.data
  rf.io.req_3.wr_en := io.regFileReq.wr_en
  
  // Default outputs
  val decodedUop = WireDefault(uopc.NOP)
  val valid = WireDefault(false.B)

  //file RISC-V Instruction Set Manual Volume I file
  //from the file page#131 every operation binary values for every opcode and function
  //ALL R-Type have opcode = 0110011
  //All I-Type have opcode = 0010011 

   //R-Type operations
   //operation depend on funct3 and funct7
   when(opcode === "b0110011".U) {

    switch(funct3) {
      is("b000".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.ADD
          valid := true.B
        }.elsewhen(funct7 === "b0100000".U) {
          decodedUop := uopc.SUB
          valid := true.B
        }
      }

      is("b001".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.SLL
          valid := true.B
        }
      }

      is("b010".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.SLT
          valid := true.B
        }
      }

      is("b011".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.SLTU
          valid := true.B
        }
      }

      is("b100".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.XOR
          valid := true.B
        }
      }

      is("b101".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.SRL
          valid := true.B
        }.elsewhen(funct7 === "b0100000".U) {
          decodedUop := uopc.SRA
          valid := true.B
        }
      }

      is("b110".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.OR
          valid := true.B
        }
      }

      is("b111".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.AND
          valid := true.B
        }
      }
    }
  }
  // I-type: opcode = 0010011
  .elsewhen(opcode === "b0010011".U) {

    switch(funct3) {

      is("b000".U) {
        decodedUop := uopc.ADDI
        valid := true.B
      }

      is("b010".U) {
        decodedUop := uopc.SLTI
        valid := true.B
      }

      is("b011".U) {
        decodedUop := uopc.SLTIU
        valid := true.B
      }

      is("b100".U) {
        decodedUop := uopc.XORI
        valid := true.B
      }

      is("b110".U) {
        decodedUop := uopc.ORI
        valid := true.B
      }

      is("b111".U) {
        decodedUop := uopc.ANDI
        valid := true.B
      }

      is("b001".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.SLLI
          valid := true.B
        }
      }

      is("b101".U) {
        when(funct7 === "b0000000".U) {
          decodedUop := uopc.SRLI
          valid := true.B
        }.elsewhen(funct7 === "b0100000".U) {
          decodedUop := uopc.SRAI
          valid := true.B
        }
      }
    }
  }

  // Outputs
  io.uop := decodedUop
  io.rd := rdAddr 
  io.operandA := rf.io.resp_1.data //read register1 data from register file 
  //select second operand value, depend one instruction type
  when(opcode === "b0110011".U) {
     io.operandB := rf.io.resp_2.data //read register2 data from register file
  }.otherwise {
     io.operandB := imm
  }
  //vaild = 1 -> so no exception invalid
  io.XcptInvalid := !valid
} 