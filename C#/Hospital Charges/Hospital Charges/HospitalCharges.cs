using System.Linq.Expressions;
using static System.Windows.Forms.VisualStyles.VisualStyleElement;

namespace Hospital_Charges
{
    public partial class HospitalCharges : Form
    {
        public HospitalCharges()
        {
            InitializeComponent();
        }

        private void calculateTotalButton_Click(object sender, EventArgs e)
        {

            try
            {
                int daysStayed = int.Parse(daysStayedText.Text);
                decimal dailyRate = decimal.Parse(dailyRateText.Text);
                decimal medicationCharges = decimal.Parse(medicationChargesText.Text);
                decimal surgicalCharges = decimal.Parse(surgicalChargesText.Text);
                decimal labFees = decimal.Parse(labFeesText.Text);
                decimal physicalTherapy = decimal.Parse(physicalTherapyText.Text);
                decimal miscCharges = decimal.Parse(miscChargesText.Text);

                decimal stayCharges = CalcStayCharges(daysStayed, dailyRate);
                decimal miscTotal = CalcMiscCharges(medicationCharges, surgicalCharges, labFees, physicalTherapy, miscCharges);
                decimal totalCharges = CalcTotalCharges(stayCharges, miscTotal);

                if (daysStayed < 0 || dailyRate <0 || medicationCharges < 0 ||
                    surgicalCharges < 0 ||  labFees < 0 || physicalTherapy < 0 || miscCharges < 0)
                {
                    MessageBox.Show("Values cannot be negative.");
                    return;
                }

                totalChargesText.Text = totalCharges.ToString("C");

                dateText.Text = DateTime.Now.ToShortDateString();
                timeText.Text = DateTime.Now.ToShortTimeString();

            }
            catch
            {
                MessageBox.Show("Please enter valid numeric values for all fields.");
            }
        }

        private decimal CalcStayCharges(int days);
        {
            return days * 350m;
        )            try
            {
                return days * dailyRate;
            }
            catch
            {
                MessageBox.Show("Error calculating stay charges.");
                return 0;
            }
        }

        private decimal CalcMiscCharges(decimal medication, decimal surgical, decimal lab, decimal physicalTherapy, decimal misc)
        {
            try
            {
                return medication + surgical + lab + physicalTherapy + misc;
            }
            catch
            {
                MessageBox.Show("Error calculating miscellaneous charges.");
                return 0;
            }
        }

        private decimal CalcTotalCharges(decimal stayCharges, decimal miscCharges)
        {
            try
            {
                return stayCharges + miscCharges;
            }
            catch
            {
                MessageBox.Show("Error calculating total charges.");
                return 0;
            }
        }

        private void WriteChargesToFile(string filePath)
        {
            try
            {
                using (StreamWriter outputFile = File.AppendText(filePath))
                {
                    outputFile.WriteLine("Date: " + dateText.Text);
                    outputFile.WriteLine("Time: " + timeText.Text);
                    outputFile.WriteLine("Total Charges: " + totalChargesText.Text);
                    outputFile.WriteLine("-----------------------------");
                }
            }
            catch
            {
                MessageBox.Show("Error writing to file.");
            }
        }
        private void clearButton_Click(object sender, EventArgs e)
        {
            //Clear everything
            daysStayedText.Text = "";
            dailyRateText.Text = "";
            medicationChargesText.Text = "";
            surgicalChargesText.Text = "";
            labFeesText.Text = "";
            physicalTherapyText.Text = "";
            miscChargesText.Text = "";
            dateText.Text = "";
            timeText.Text = "";
            totalChargesText.Text = "";
        }

        private void ClearForm()
        {
            daysStayedText.Text = "";
            dailyRateText.Text = "";
            medicationChargesText.Text = "";
            surgicalChargesText.Text = "";
            labFeesText.Text = "";
            physicalTherapyText.Text = "";
            miscChargesText.Text = "";
            dateText.Text = "";
            timeText.Text = "";
            totalChargesText.Text = "";
        }

        private void clearTooStripMenuItem_Click(object sender, EventArgs e)
        {
            ClearForm();
        }

        private void exitButton_Click(object sender, EventArgs e)
        {
            this.Close();
        }

        private void exitToolStripMenuItem_Click(object sender, EventArgs e)
        {
            close();
        }

        private void saveToFileButton_Click(object sender, EventArgs e)
        {
            SaveFileDialog saveFileDialog = new SaveFileDialog();
            saveFileDialog.Filter = "Text Files (*.txt)|*.txt";
            saveFileDialog.Title = "Save Charges";

            if (saveFileDialog.ShowDialog() == DialogResult.OK)
            {
                WriteChargesToFile(saveFileDialog.FileName);
                MessageBox.Show("Charges saved successfully.");
            }
        }

        

}
