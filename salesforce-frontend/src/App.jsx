
import { useEffect, useState } from "react";
import "./App.css";
import API_URL from "./Config";
const objectFields = {
  Account: [
    { name: "Name", label: "Account Name", required: true },
    { name: "Phone", label: "Phone" },
    { name: "Website", label: "Website" },
    { name: "Industry", label: "Industry" },
  ],

  Opportunity: [
    { name: "Name", label: "Opportunity Name", required: true },
    {
      name: "StageName",
      label: "Stage",
      type: "select",
      required: true,
      options: [
        "Prospecting",
        "Qualification",
        "Needs Analysis",
        "Value Proposition",
        "Id. Decision Makers",
        "Perception Analysis",
        "Proposal/Price Quote",
        "Negotiation/Review",
        "Closed Won",
        "Closed Lost",
      ],
    },
    { name: "Amount", label: "Amount", type: "number" },
    { name: "CloseDate", label: "Close Date", type: "date", required: true },
  ],

  Lead: [
    { name: "FirstName", label: "First Name" },
    { name: "LastName", label: "Last Name", required: true },
    { name: "Company", label: "Company", required: true },
    { name: "Email", label: "Email", type: "email" },
    {
      name: "Status",
      label: "Status",
      type: "select",
      required: true,
      options: ["New", "Working", "Nurturing", "Qualified", "Unqualified"],
    },
  ],

  Contact: [
    { name: "FirstName", label: "First Name" },
    { name: "LastName", label: "Last Name", required: true },
    { name: "Email", label: "Email", type: "email" },
    { name: "Phone", label: "Phone" },
    { name: "Title", label: "Title" },
  ],

  Case: [
  {
    name: "CaseNumber",
    label: "Case Number",
    readonly: true
  },
  {
    name: "Subject",
    label: "Subject",
    required: true
  },
  {
    name: "Status",
    label: "Status",
    type: "select",
    required: true,
    options: ["New", "Working", "Escalated", "Closed"]
  },
  {
    name: "Origin",
    label: "Origin",
    type: "select",
    required: true,
    options: ["Phone", "Email", "Web"]
  },
  {
    name: "Priority",
    label: "Priority",
    type: "select",
    options: ["Low", "Medium", "High"]
  }
],
};

function App() {
  const [selectedObject, setSelectedObject] = useState("Account");
  const [records, setRecords] = useState([]);
  const [totalSize, setTotalSize] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [success, setSuccess] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({});
  const [saving, setSaving] = useState(false);
  const [nextRecordsUrl, setNextRecordsUrl] = useState(null);
  const [pageHistory, setPageHistory] = useState([]);
  const fields = objectFields[selectedObject];



const loadRecords = async (objectName) => {
  try {
    setLoading(true);
    setError("");

    const response = await fetch(
      `${API_URL}/api/salesforce/records/${objectName}`,
      {
        method: "GET",
        credentials: "include"
      }
    );

    if (!response.ok) {
      throw new Error("Failed to load records");
    }

    const data = await response.json();

    console.log("Salesforce response:", data);
    console.log("Salesforce records:", data.records);

    setRecords(Array.isArray(data.records) ? data.records : []);
    setTotalSize(data.totalSize || 0);
    setNextRecordsUrl(data.nextRecordsUrl || null);
    setPageHistory([]);

  } catch (err) {
    console.error("Loading error:", err);
    setError(err.message);
    setRecords([]);
  } finally {
    setLoading(false);
  }
};


   useEffect(() => {
   loadRecords(selectedObject);
}, [selectedObject]);

  function handleInputChange(name, value) {
    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }


const handleDelete = async (recordId) => {
  if (!recordId) {
    setError("Salesforce record ID is missing!");
    return;
  }

  if (!window.confirm("Are you sure you want to delete this record?")) {
    return;
  }

  try {
    setError("");
    setSuccess("");

    // Get CSRF token
    const csrfResponse = await fetch(`${API_URL}/api/csrf`, {
      method: "GET",
      credentials: "include",
    });

    if (!csrfResponse.ok) {
      throw new Error("Failed to obtain CSRF token");
    }

    const csrf = await csrfResponse.json();

    console.log("CSRF response:", csrf);

    // Delete record
    const response = await fetch(
      `${API_URL}/api/salesforce/records/${selectedObject}/${recordId}`,
      {
        method: "DELETE",
        credentials: "include",
        headers: {
          [csrf.headerName]: csrf.token,
        },
      }
    );

    const responseText = await response.text();

    if (!response.ok) {
      console.error("Delete response:", response.status, responseText);
      throw new Error(
        `Delete failed (${response.status}): ${responseText}`
      );
    }

    setSuccess("Record deleted successfully!");

    await loadRecords(selectedObject);

  } catch (err) {
    console.error("Delete error:", err);
    setError(err.message);
  }
};


async function handleCreate(event) {
  event.preventDefault();

  setSaving(true);
  setError("");
  setSuccess("");

  try {
    // Get CSRF token
    const csrfResponse = await fetch(`${API_URL}/api/csrf`, {
      method: "GET",
      credentials: "include",
    });

    if (!csrfResponse.ok) {
      throw new Error("Failed to obtain CSRF token");
    }

    const csrf = await csrfResponse.json();

    console.log("CSRF response:", csrf);

    // Prepare payload
    const payload = {};

    fields.forEach((field) => {
  const value = formData[field.name];

  if (
    !field.readonly &&
    value !== undefined &&
    value !== ""
  ) {
    payload[field.name] =
      field.type === "number" ? Number(value) : value;
  }
});

    const isEditing = editingId !== null;

    const url = isEditing
      ? `${API_URL}/api/salesforce/records/${selectedObject}/${editingId}`
      : `${API_URL}/api/salesforce/records/${selectedObject}`;

    const response = await fetch(url, {
      method: isEditing ? "PUT" : "POST",
      credentials: "include",
      headers: {
        "Content-Type": "application/json",
        [csrf.headerName]: csrf.token,
      },
      body: JSON.stringify(payload),
    });

    const responseText = await response.text();

    if (!response.ok) {
      console.error("Save response:", response.status, responseText);

      throw new Error(
        `Save failed (${response.status}): ${responseText}`
      );
    }

    setSuccess(
      isEditing
        ? "Record updated successfully!"
        : "Record created successfully!"
    );

    setFormData({});
    setEditingId(null);
    setShowForm(false);

    await loadRecords(selectedObject);

  } catch (err) {
    console.error("Save error:", err);
    setError(err.message);
  } finally {
    setSaving(false);
  }
}

  function handleEdit(record) {
   const initialData = {};

  fields.forEach((field) => {
    initialData[field.name] = record[field.name] ?? "";
  });

  setFormData(initialData);
  setEditingId(record.Id);
  setShowForm(true);
  setError("");
  setSuccess("");
  }


  return (
    <div className="app">
      <h1>Salesforce CRUD Application</h1>

      <div className="object-selector">
        <label>Select Salesforce Object: </label>

        <select
          value={selectedObject}
          onChange={(e) => setSelectedObject(e.target.value)}
        >
          {Object.keys(objectFields).map((object) => (
            <option key={object} value={object}>
              {object}
            </option>
          ))}
        </select>
      </div>

     <div className="record-header">
       <h2>{selectedObject} Records</h2>

       <button
         onClick={() => {
           setFormData({});
           setEditingId(null);
           setShowForm(!showForm);
           setError("");
           setSuccess("");
         }}
       >
         {showForm ? "Cancel" : "+ Create Record"}
       </button>
     </div>

      {showForm && (
        <form className="record-form" onSubmit={handleCreate}>
        <h3>{editingId ? "Edit" : "Create"} {selectedObject}</h3>

          {fields.map((field) => (
            <div className="form-group" key={field.name}>
              <label>
                {field.label}
                {field.required ? " *" : ""}
              </label>

              {field.type === "select" ? (
                <select
                  value={formData[field.name] || ""}
                  required={field.required}
                  onChange={(e) =>
                    handleInputChange(field.name, e.target.value)
                  }
                >
                  <option value="">Select {field.label}</option>
                  {field.options.map((option) => (
                    <option key={option} value={option}>
                      {option}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                   type={field.type || "text"}
                   value={formData[field.name] || ""}
                   required={field.required}
                   readOnly={field.readonly || false}
                   onChange={(e) =>
                   handleInputChange(field.name, e.target.value)
                  }
                />
              )}
            </div>
          ))}

          <button type="submit" disabled={saving}>
            {saving
              ? "Saving..."
              : editingId
                ? "Update Record"
                : "Save Record"}
          </button>
        </form>
      )}

      {success && <p className="success">{success}</p>}
      {error && <p className="error">{error}</p>}

      {loading && <p>Loading records...</p>}

      {!loading && !error && (
        <>
          <div className="table-container">
            <table>
            <thead>
              <tr>
                {fields.map((field) => (
                  <th key={field.name}>{field.label}</th>
                ))}

                 <th>Action</th>

              </tr>
            </thead>

            <tbody>
              {records.map((record) => (
                <tr key={record.Id}>
                  {fields.map((field) => (
                    <td key={field.name}>
                      {record[field.name] ?? "-"}
                    </td>
                  ))}
                    <td>
                        <button onClick={() => handleEdit(record)}>
                            Edit
                           </button>
                            <button
                               onClick={() => handleDelete(record.Id)}
                               style={{ marginLeft: "8px", backgroundColor: "#dc3545" }}
                             >
                               Delete
                             </button>
                            </td>
                </tr>
              ))}
            </tbody>
          </table>
          </div>
          <p>Total Records: {totalSize}</p>

          {records.length === 0 && <p>No records found.</p>}
        </>
      )}
    </div>
  );
}

export default App;
