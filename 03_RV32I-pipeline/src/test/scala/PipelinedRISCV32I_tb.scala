// ADS I Class Project
// Pipelined RISC-V Core
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/15/2023 by Tobias Jauch (@tojauch)

package PipelinedRV32I_Tester

import chisel3._
import chiseltest._
import PipelinedRV32I._
import org.scalatest.flatspec.AnyFlatSpec

class PipelinedRISCV32ITest extends AnyFlatSpec with ChiselScalatestTester {

"RV32I_BasicTester" should "work" in {
    test(new PipelinedRV32I("src/test/programs/BinaryFile_pipelined")).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

      dut.clock.setTimeout(0)
      dut.clock.step(5)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(4.U)     // ADDI x1, x0, 4
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(5.U)     // ADDI x2, x0, 5
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(9.U)     // ADD x3, x1, x2
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(2047.U)  // ADDI x4, x0, 2047
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(16.U)    // ADDI x5, x0, 16
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(2031.U)  // SUB x6, x4, x5
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(2022.U)  // XOR x7, x6, x3
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(2047.U)  // OR x8, x6, x5
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // AND x9, x6, x5
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // ADDI x0, x0, 0
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(64704.U) // SLL x10, x7, x2
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(63.U)    // SRL x11, x7, x2
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(63.U)    // SRA x12, x7, x2
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // SLT x13, x4, x4
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // SLT x13, x4, x5
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(1.U)     // SLT x13, x5, x4
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // SLTU x13, x4, x4
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(0.U)     // SLTU x13, x4, x5
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(1.U)     // SLTU x13, x5, x4
      dut.io.exception.expect(false.B)

      // Test ADDI x14, x0, -1
      dut.clock.step(1)
      dut.io.result.expect("hFFFFFFFF".U)
      dut.io.exception.expect(false.B)

      // Test ANDI x15, x4, 255
      dut.clock.step(1)
      dut.io.result.expect(255.U)
      dut.io.exception.expect(false.B)

      // Test ORI x16, x0, 256
      dut.clock.step(1)
      dut.io.result.expect(256.U)
      dut.io.exception.expect(false.B)

      // Test XORI x17, x4, 255
      dut.clock.step(1)
      dut.io.result.expect(1792.U)
      dut.io.exception.expect(false.B)

      // Test SLLI x18, x1, 3
      dut.clock.step(1)
      dut.io.result.expect(32.U)
      dut.io.exception.expect(false.B)

      // Test SRLI x19, x4, 2
      dut.clock.step(1)
      dut.io.result.expect(511.U)
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect(1.U)     // SLTU x13, x5, x4
      dut.io.exception.expect(false.B)

      dut.clock.step(1)
      dut.io.result.expect("h80000000".U)     // SLTU x13, x5, x4
      dut.io.exception.expect(false.B)
      
      // Test SRAI x20, x14, 4
      dut.clock.step(1)
      dut.io.result.expect("hF8000000".U)
      dut.io.exception.expect(false.B)

      // Test SLTI x21, x14, 0
      dut.clock.step(1)
      dut.io.result.expect(1.U)
      dut.io.exception.expect(false.B)

      // Test SLTIU x22, x14, 1
      dut.clock.step(1)
      dut.io.result.expect(0.U)
      dut.io.exception.expect(false.B)

      // Test invalid instruction: DIV x3, x2, x1
      // (unsupported M-extension instruction)
      dut.clock.step(1)
      dut.io.exception.expect(true.B)

      // Test invalid opcode: 00000000
      dut.clock.step(1)
      dut.io.exception.expect(true.B)

      // Test invalid SLLI encoding: 40309913
      dut.clock.step(1)
      dut.io.exception.expect(true.B)

      // Test invalid SRLI encoding: 20325993
      dut.clock.step(1)
      dut.io.exception.expect(true.B)

      // Test invalid R-type ADD encoding: 022081b3
      dut.clock.step(1)
      dut.io.exception.expect(true.B)

      // Test x0 register: ADDI x0, x0, 7
      dut.clock.step(1)
      dut.io.result.expect(7.U)
      dut.io.exception.expect(false.B)

      // Test SLLI boundary shift amount: 31
      dut.clock.step(1)
      dut.io.result.expect(0.U)
      dut.io.exception.expect(false.B)

      // Test SRLI boundary shift amount: 31
      dut.clock.step(1)
      dut.io.result.expect(0.U)
      dut.io.exception.expect(false.B)

      // Test SRAI boundary shift amount: 31
      dut.clock.step(1)
      dut.io.result.expect("hFFFFFFFF".U)
      dut.io.exception.expect(false.B)

      // Test SLT: signed comparison (-1 < 5)
      dut.clock.step(1)
      dut.io.result.expect(1.U)
      dut.io.exception.expect(false.B)

      // Test SLTU: unsigned comparison (0xFFFFFFFF < 5)
      dut.clock.step(1)
      dut.io.result.expect(0.U)
      dut.io.exception.expect(false.B)
    }
  }
}