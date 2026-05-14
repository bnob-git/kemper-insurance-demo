import * as XLSX from 'xlsx';
import * as path from 'path';
import * as fs from 'fs';

const TEST_DATA_BASE_PATH = path.resolve(__dirname, '../../testdata');

export function readSheetData(
  fileName: string,
  sheetName: string
): Record<string, string>[] {
  const filePath = path.join(TEST_DATA_BASE_PATH, fileName);
  if (!fs.existsSync(filePath)) {
    throw new Error(`Test data file not found: ${filePath}`);
  }

  const workbook = XLSX.readFile(filePath);
  const sheet = workbook.Sheets[sheetName];
  if (!sheet) {
    throw new Error(`Sheet '${sheetName}' not found in ${fileName}`);
  }

  const data = XLSX.utils.sheet_to_json<Record<string, string>>(sheet, { defval: '' });
  return data;
}

export function readSheetDataFromPath(
  absolutePath: string,
  sheetName: string
): Record<string, string>[] {
  if (!fs.existsSync(absolutePath)) {
    throw new Error(`File not found: ${absolutePath}`);
  }

  const workbook = XLSX.readFile(absolutePath);
  const sheet = workbook.Sheets[sheetName];
  if (!sheet) {
    throw new Error(`Sheet '${sheetName}' not found in ${absolutePath}`);
  }

  return XLSX.utils.sheet_to_json<Record<string, string>>(sheet, { defval: '' });
}

export function getSheetNames(fileName: string): string[] {
  const filePath = path.join(TEST_DATA_BASE_PATH, fileName);
  if (!fs.existsSync(filePath)) {
    throw new Error(`Test data file not found: ${filePath}`);
  }

  const workbook = XLSX.readFile(filePath);
  return workbook.SheetNames;
}

export function getRowCount(fileName: string, sheetName: string): number {
  return readSheetData(fileName, sheetName).length;
}

export function getCellValue(
  fileName: string,
  sheetName: string,
  rowIndex: number,
  columnHeader: string
): string {
  const rows = readSheetData(fileName, sheetName);
  if (rowIndex >= rows.length) {
    throw new Error(`Row index ${rowIndex} out of range (max ${rows.length - 1})`);
  }
  return rows[rowIndex][columnHeader] || '';
}
