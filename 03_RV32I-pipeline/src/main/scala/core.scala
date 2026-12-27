// ADS I Class Project
// Pipelined RISC-V Core
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/15/2023 by Tobias Jauch (@tojauch)

/*
The goal of this task is to implement a 5-stage pipeline that features a subset of RV32I (all R-type and I-type instructions). 

    Instruction Memory:
        The CPU has an instruction memory (IMem) with 4096 words, each of 32 bits.
        The content of IMem is loaded from a binary file specified during the instantiation of the MultiCycleRV32Icore module.

    CPU Registers:
        The CPU has a program counter (PC) and a register file (regFile) with 32 registers, each holding a 32-bit value.
        Register x0 is hard-wired to zero.

    Microarchitectural Registers / Wires:
        Various signals are defined as either registers or wires depending on whether they need to be used in the same cycle or in a later cycle.

    Processor Stages:
        The FSM of the processor has five stages: fetch, decode, execute, memory, and writeback.
        All stages are active at the same time and process different instructions simultaneously.

        Fetch Stage:
            The instruction is fetched from the instruction memory based on the current value of the program counter (PC).

        Decode Stage:
            Instruction fields such as opcode, rd, funct3, and rs1 are extracted.
            For R-type instructions, additional fields like funct7 and rs2 are extracted.
            Control signals (isADD, isSUB, etc.) are set based on the opcode and funct3 values.
            Operands (operandA and operandB) are determined based on the instruction type.

        Execute Stage:
            Arithmetic and logic operations are performed based on the control signals and operands.
            The result is stored in the aluResult register.

        Memory Stage:
            No memory operations are implemented in this basic CPU.

        Writeback Stage:
            The result of the operation (writeBackData) is written back to the destination register (rd) in the register file.

    Check Result:
        The final result (writeBackData) is output to the io.check_res signal.
        The exception signal is also passed to the wrapper module. It indicates whether an invalid instruction has been encountered.
        In the fetch stage, a default value of 0 is assigned to io.check_res.
*/

package core_tile

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFile
import uopc._


class PipelinedRV32Icore (BinaryFile: String) extends Module {
  val io = IO(new Bundle {
    //ToDo: Add I/O ports
    val exception = Output(Bool())
    val check_res    = Output(UInt(32.W))
  })

//ToDo: Add your implementation according to the specification above here 
 
 // -----------------------------------------
 // Instruction Fetch
 // -----------------------------------------
 val Fetch = Module(new IF(BinaryFile))
 val ifBarrier = Module(new IFBarrier)
 
 //pass instruction to fetch barrier
 ifBarrier.io.inInstr := Fetch.io.instr     


 // -----------------------------------------
 // Instruction Decode
 // -----------------------------------------
 val Decode = Module(new ID)
 val idBarrier = Module(new IDBarrier)

 //get instruction from fetch barrier
 Decode.io.Instr := ifBarrier.io.outInstr    
 
 //pass values to Decode Barrier
 idBarrier.io.inUOP := Decode.io.uop
 idBarrier.io.inRD := Decode.io.rd
 idBarrier.io.inOperandA := Decode.io.operandA
 idBarrier.io.inOperandB := Decode.io.operandB
 idBarrier.io.inXcptInvalid := Decode.io.XcptInvalid


 // -----------------------------------------
 // Instruction Execution
 // -----------------------------------------
 val Excute = Module(new EX)
 val exBarrier = Module(new EXBarrier)

 //get values from the Decode Barrier
 Excute.io.inUOP := idBarrier.io.outUOP
 Excute.io.inOperandA := idBarrier.io.outOperandA
 Excute.io.inOperandB := idBarrier.io.outOperandB
 Excute.io.inXcptInvalid := idBarrier.io.outXcptInvalid
 
 //pass values to Execute Barrier
 exBarrier.io.inAluResult := Excute.io.aluResult
 exBarrier.io.inXcptInvalid := Excute.io.exception
 
 //this value from the Decode Barrier
 exBarrier.io.inRD := idBarrier.io.outRD


 // -----------------------------------------
 // Memory Access
 // No memory operations implemented
 // -----------------------------------------
 val memBarrier = Module(new MEMBarrier)
 
 //Pass values from Excute Barrier to Memory Barrier
 memBarrier.io.inAluResult := exBarrier.io.outAluResult
 memBarrier.io.inRD := exBarrier.io.outRD
 memBarrier.io.inException := exBarrier.io.outXcptInvalid


 // -----------------------------------------
 // Write Back
 // -----------------------------------------
 val writeBack = Module(new WB)
 val wbBarrier = Module(new WBBarrier)
 
 //get values from Memory Barrier
 writeBack.io.aluResult := memBarrier.io.outAluResult
 writeBack.io.rd := memBarrier.io.outRD
 //this input Exception not mentioned in the specification of the write Back file
 //but we have to add that input
 //To prevent invalid instructions from writing to the register file
 writeBack.io.inXcptInvalid := memBarrier.io.outException

 //write back to register file in the Decode Stage
 Decode.io.regFileReq := writeBack.io.regFileReq
 
 //Pass the output check value to the Barrier
 wbBarrier.io.inCheckRes := writeBack.io.check_res

 //exception valeue form the Memory Barrier
 wbBarrier.io.inXcptInvalid := memBarrier.io.outException

 // -----------------------------------------
 // Core Outputs
 // -----------------------------------------
 io.check_res := wbBarrier.io.outCheckRes
 io.exception := wbBarrier.io.outXcptInvalid

}
